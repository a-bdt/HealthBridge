import argparse
import ftplib
import hashlib
import io
import os
import re
import ssl
import sys
import urllib.error
import urllib.request
import uuid
from pathlib import Path


HOST = 'www680.your-server.de'
PUBLIC_ORIGIN = 'https://abdt.eu'
PROJECTS = {
    'healthbridge': 'HealthBridge_ORG-005_OnePager',
    'uplaivel': 'uplAIvel_Onepager',
}


class HetznerFTPS(ftplib.FTP_TLS):
    def ntransfercmd(self, cmd, rest=None):
        connection, size = ftplib.FTP.ntransfercmd(self, cmd, rest)
        try:
            protected = self.context.wrap_socket(
                connection, server_hostname=self.host, session=self.sock.session
            )
        except Exception:
            connection.close()
            raise
        return protected, size


def release_pdfs(documents, project):
    name = re.escape(PROJECTS[project])
    pattern = re.compile(rf'{name}_v(\d+(?:\.\d+)*)_(DE|EN)(_getaggt)?\.pdf', re.IGNORECASE)
    chosen = {}
    for path in sorted(documents.iterdir()):
        match = pattern.fullmatch(path.name)
        if not path.is_file() or path.is_symlink() or not match:
            continue
        release, language, tagged = match.groups()
        key = (language.lower(), bool(tagged))
        version = tuple(int(part) for part in release.split('.'))
        while len(version) > 1 and version[-1] == 0:
            version = version[:-1]
        previous = chosen.get(key)
        if previous is not None and version == previous[0]:
            raise ValueError(f'Two files specify the same {language} version and format.')
        if previous is None or version > previous[0]:
            chosen[key] = (version, path)
    if not {('de', False), ('en', False)} <= chosen.keys():
        raise ValueError(f'Provide one German and one English release PDF for {project}.')
    for (language, tagged), (version, path) in sorted(chosen.items()):
        if tagged and version != chosen[(language, False)][0]:
            print(f'Notice: {path.name} and the current original have different versions.', file=sys.stderr)
    return {
        f'onepager-{language}{"-getaggt" if tagged else ""}.pdf': path
        for (language, tagged), (_, path) in sorted(chosen.items())
    }


def pdf_bytes(path):
    data = path.read_bytes()
    if not data.startswith(b'%PDF-') or b'%%EOF' not in data[-4096:]:
        raise ValueError(f'Invalid PDF: {path.name}.')
    return data


def live_digest(project, name):
    url = f'{PUBLIC_ORIGIN}/{project}/{name}'
    request = urllib.request.Request(url, headers={'Cache-Control': 'no-cache'})
    try:
        with urllib.request.urlopen(request, timeout=20) as response:
            if response.geturl() != url:
                raise RuntimeError(f'Unexpected redirect for {url}.')
            return hashlib.sha256(response.read()).digest()
    except urllib.error.HTTPError as error:
        if error.code == 404:
            return None
        raise


def upload(project, changed):
    username = os.environ.get('HETZNER_FTPS_USER', '')
    password = os.environ.get('HETZNER_FTPS_PASSWORD', '')
    if not username or not password:
        raise ValueError('Set HETZNER_FTPS_USER and HETZNER_FTPS_PASSWORD in GitHub Actions.')
    with HetznerFTPS(context=ssl.create_default_context(), timeout=25) as ftp:
        ftp.connect(HOST, 21)
        ftp.login(username, password)
        ftp.prot_p()
        ftp.cwd('/')
        for name, data in changed.items():
            temporary = f'.abdt-upload-{uuid.uuid4().hex}'
            ftp.storbinary(f'STOR {temporary}', io.BytesIO(data))
            ftp.rename(temporary, name)
            if live_digest(project, name) != hashlib.sha256(data).digest():
                raise RuntimeError(f'The public PDF did not match the upload: {project}/{name}.')
            print(f'Published {PUBLIC_ORIGIN}/{project}/{name}')


def main():
    parser = argparse.ArgumentParser(description='Publish the German and English project onepagers.')
    parser.add_argument('project', choices=PROJECTS)
    parser.add_argument('--docs', type=Path, default=Path('docs'))
    parser.add_argument('--check', action='store_true')
    args = parser.parse_args()
    sources = release_pdfs(args.docs, args.project)
    files = {name: pdf_bytes(path) for name, path in sources.items()}
    for name, path in sources.items():
        print(f'{path.name} -> {args.project}/{name}')
    if args.check:
        return
    changed = {
        name: data for name, data in files.items()
        if live_digest(args.project, name) != hashlib.sha256(data).digest()
    }
    if changed:
        upload(args.project, changed)
    else:
        print('All public PDFs already match the repository.')


if __name__ == '__main__':
    try:
        main()
    except (OSError, ValueError, RuntimeError, ftplib.Error) as error:
        print(f'Onepager deployment failed: {error}', file=sys.stderr)
        sys.exit(1)

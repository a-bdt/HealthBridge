# One Ecosystem – Two Bridges

**OpenBridge & HealthBridge · Discussion concept · v0.2 · 6 December 2026**

A local-first ecosystem could support two complementary flows: selective export of existing health data and validated import of externally sourced information.

## Illustrative future scenario

```mermaid
flowchart TD
    OV["OpenVitals"]
    OB["OpenBridge"]
    AI["External service or AI"]
    HB["HealthBridge"]
    HC["Health Connect"]
    OV -->|"Authorised training history"| OB
    OB -.->|"Proposed export"| AI
    AI -.->|"Structured training plan"| HB
    HB -.->|"Proposed import after review"| HC
    HC -->|"Supported data"| OV
```

**OpenBridge** reads explicitly authorised data from OpenVitals' local read-only interface and can forward it to an online service. VertMatch is a documented example. Export to an AI service is a proposed use case.

**HealthBridge** accepts externally prepared structured information, validates it locally, presents a preview, and writes to Health Connect after user confirmation. **Nutrition is the current use case. Training-plan import is a candidate for exploration.**

For example, someone could share selected training history with an external service. That service could prepare a structured plan. HealthBridge could then review and import it, subject to supported Health Connect record types and compatibility with OpenVitals.

## Shared principles

- Local core processing and explicit user control over each transfer.
- No HealthBridge cloud for health data.
- Independent tools, with no mandatory dependency on either companion app.
- OpenVitals can keep its local operation without internet permission.

## Questions for discussion

Is an inbound bridge already planned? Could independent apps complement one another through an open, versioned exchange format?

This is a discussion proposal. It does not announce a partnership, an implemented training integration, or a release. OpenBridge source and end-to-end compatibility for the illustrated scenario have not been independently verified.

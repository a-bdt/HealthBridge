// SPDX-FileCopyrightText: 2026 Andreas Behrendt (abdt)
// SPDX-License-Identifier: AGPL-3.0-or-later

package de.opennutrition.bridge

internal val nutritionPrompt = """
    HealthBridge · Ernährung · Importanweisung 1.1
    Nutze ein beigefügtes Foto, um die Mahlzeit oder das Getränk zu erkennen. Frage nach der tatsächlich verzehrten
    Menge und nach Angaben, die sich aus dem Foto oder der Beschreibung nicht sicher entnehmen lassen.
    Erstelle anschließend für die tatsächlich gegessene Portion genau ein JSON-Objekt
    nach dem Schema nutrition-bridge/1. Gib die fertige Antwort ausschließlich als einen Markdown-Codeblock
    mit der Sprachkennung json zurück, damit sie sich am Stück kopieren lässt. Kein Begleittext, keine Markdown-Tabelle und kein Link.
    Pflichtfelder: schema, name und mindestens ein bekannter Wert aus den folgenden Feldern.
    Energie: energy_kcal in kcal. Protein, Kohlenhydrate, Fett, Zucker und Ballaststoffe:
    protein_g, carbohydrates_g, fat_g, sugar_g, fiber_g jeweils in g.
    Flüssigkeit: water_ml in ml. Koffein: caffeine_mg in mg. Nährwerte sind JSON-Zahlen
    mit Dezimalpunkt ohne Einheit. Unbekannte Werte auslassen. Null als Zahl nur bei
    einer tatsächlich bekannten Null. Keine unbelegten Werte erfinden. Wenn eine
    Schätzung notwendig ist, zuerst nachfragen und eine Schätzung nur nach Zustimmung ausgeben.
    Optional: meal_type als breakfast, lunch, dinner oder snack und datetime als lokaler
    ISO-Zeitpunkt, falls vom Benutzer angegeben. Das Beispiel enthält synthetische Werte.
    {"schema":"nutrition-bridge/1","name":"Beispielmahlzeit","meal_type":"snack","energy_kcal":250,"protein_g":20,"carbohydrates_g":20,"fat_g":10,"water_ml":250}
""".trimIndent()

internal val nutritionPromptEnglish = """
    HealthBridge · Nutrition · Import instructions 1.1
    Use an attached photo to identify the meal or drink. Ask how much was actually consumed and clarify
    details that cannot be determined from the photo or description.
    Then return exactly one JSON object using the nutrition-bridge/1 schema
    for the portion actually eaten. Return the final answer as a single Markdown code block tagged json
    so it can be copied as a whole. Do not include surrounding prose, a Markdown table or a link.
    Required fields: schema, name and at least one known field from this list.
    Energy: energy_kcal in kcal. Protein, carbohydrates, fat, sugar and fiber:
    protein_g, carbohydrates_g, fat_g, sugar_g, fiber_g in g.
    Fluid: water_ml in ml. Caffeine: caffeine_mg in mg. Use JSON numbers with
    a decimal point and no unit. Omit unknown values. Use numeric zero only when
    actually known. If an estimate is needed, ask the user before providing it.
    Optional: meal_type as breakfast, lunch, dinner or snack, and datetime as a
    local ISO timestamp if the user provides it. This example uses synthetic values.
    {"schema":"nutrition-bridge/1","name":"Example meal","meal_type":"snack","energy_kcal":250,"protein_g":20,"carbohydrates_g":20,"fat_g":10,"water_ml":250}
""".trimIndent()

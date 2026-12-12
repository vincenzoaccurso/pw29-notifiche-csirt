"""
Genera la migrazione Flyway che carica una versione della Tassonomia Cyber ACN
a partire dal CSV estratto dal documento ufficiale.

Uso:
    python strumenti/genera_migrazione_tassonomia.py docs/tassonomia/tc-acn-2.0.csv \
        --versione 2.0 --pubblicazione 2025-11 --acquisizione 2026-12-12 \
        --out src/main/resources/db/migration/V3__tassonomia_acn_2_0.sql

Per una nuova versione della tassonomia basta un nuovo CSV e una nuova migrazione:
il codice Java non cambia.
"""
import argparse
import csv


def q(s):
    return "'" + s.replace("'", "''") + "'"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("csv")
    ap.add_argument("--versione", required=True)
    ap.add_argument("--pubblicazione", required=True)
    ap.add_argument("--acquisizione", required=True)
    ap.add_argument("--out", required=True)
    a = ap.parse_args()

    with open(a.csv, encoding="utf-8") as f:
        righe = list(csv.DictReader(f))

    v = q(a.versione)
    ver = f"(SELECT id FROM tc_versione WHERE codice = {v})"
    out = [
        f"-- Tassonomia Cyber ACN versione {a.versione} (pubblicata {a.pubblicazione}),",
        f"-- acquisita il {a.acquisizione}. File generato da strumenti/genera_migrazione_tassonomia.py: non modificare a mano.",
        "",
        "INSERT INTO tc_versione (codice, data_pubblicazione, data_acquisizione, fonte, attiva) VALUES "
        f"({v}, {q(a.pubblicazione)}, DATE {q(a.acquisizione)}, "
        f"{q('docs/tassonomia/ACN_Tassonomia_Cyber_v' + a.versione + '_acquisita_' + a.acquisizione + '.pdf')}, TRUE);",
        "",
    ]
    for r in righe:
        if r["tipo"] == "MACROCATEGORIA":
            out.append(
                f"INSERT INTO tc_macrocategoria (versione_id, codice, nome) VALUES ({ver}, {q(r['codice'])}, {q(r['nome'])});")
    out.append("")
    for r in righe:
        if r["tipo"] == "PREDICATO":
            mac = f"(SELECT id FROM tc_macrocategoria WHERE versione_id = {ver} AND codice = {q(r['macrocategoria'])})"
            out.append(
                f"INSERT INTO tc_predicato (macrocategoria_id, codice, nome, sezione) VALUES ({mac}, {q(r['codice'])}, {q(r['nome'])}, {q(r['sezione'])});")
    out.append("")

    def pred(r):
        return (f"(SELECT p.id FROM tc_predicato p JOIN tc_macrocategoria m ON p.macrocategoria_id = m.id "
                f"WHERE m.versione_id = {ver} AND p.codice = {q(r['macrocategoria'] + ':' + r['predicato'])})")

    for r in righe:
        if r["tipo"] == "SOTTO_PREDICATO":
            out.append(
                f"INSERT INTO tc_sotto_predicato (predicato_id, codice, nome) VALUES ({pred(r)}, {q(r['codice'])}, {q(r['nome'])});")
    out.append("")
    for r in righe:
        if r["tipo"] == "VALORE":
            if r["sotto_predicato"]:
                sp = (f"(SELECT s.id FROM tc_sotto_predicato s WHERE s.predicato_id = {pred(r)} "
                      f"AND s.codice = {q(r['codice'].split(':')[0] + ':' + r['predicato'] + '_' + r['sotto_predicato'])})")
            else:
                sp = "NULL"
            out.append(
                "INSERT INTO tc_valore (versione_id, predicato_id, sotto_predicato_id, codice, nome, sezione, descrizione) VALUES "
                f"({ver}, {pred(r)}, {sp}, {q(r['codice'])}, {q(r['nome'])}, {q(r['sezione'])}, {q(r['descrizione'])});")
    with open(a.out, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(out) + "\n")


if __name__ == "__main__":
    main()

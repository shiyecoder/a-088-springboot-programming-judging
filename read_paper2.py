# -*- coding: utf-8 -*-
"""使用 python-docx 读取 论文.docx，输出到 论文.txt（含段落与表格）"""
from docx import Document

doc = Document('论文.docx')

lines = []
lines.append("=== 段落内容 ===")
for p in doc.paragraphs:
    t = p.text.strip()
    if t:
        lines.append(t)

lines.append("\n=== 表格内容 ===")
for ti, table in enumerate(doc.tables, 1):
    lines.append(f"\n--- 表格 {ti} (行数 {len(table.rows)}) ---")
    for row in table.rows:
        cells = [c.text.strip() for c in row.cells]
        lines.append(" | ".join(cells))

with open('论文.txt', 'w', encoding='utf-8') as f:
    f.write("\n".join(lines))

print("OK, total paragraphs:", len(doc.paragraphs), "tables:", len(doc.tables))

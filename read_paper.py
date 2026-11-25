# -*- coding: utf-8 -*-
"""
读取 论文.docx 文档内容，提炼系统功能需求。
仿照 read_doc.py，使用 Word COM 接口读取 .docx 文件。
"""
import win32com.client
import os

# 打开文档
doc_file = '论文.docx'
abs_path = os.path.abspath(doc_file)

# 使用 Word COM 接口打开文档
word = win32com.client.Dispatch("Word.Application")
word.Visible = False  # 不显示 Word 窗口
doc = word.Documents.Open(abs_path)

# 提取所有段落文本
paragraphs_text = []
for para in doc.Paragraphs:
    text = para.Range.Text.strip()
    if text:
        paragraphs_text.append(text)

# 提取与系统功能相关的段落
function_keywords = ['功能', '模块', '需求', '管理员', '教师', '学生', '用户', '题目', '判题',
                     '编程', '提交', '代码', '竞赛', '比赛', '题库', '评测', '排行', '权限',
                     '角色', '菜单', '公告', '讨论', '班级', '作业', '成绩', '统计']
print("=== 与系统功能相关的段落 ===")
for i, text in enumerate(paragraphs_text):
    if any(keyword in text for keyword in function_keywords):
        if len(text) > 30:  # 过滤太短的段落
            print(f"段落 {i+1}: {text[:600]}")

# 提取所有表格，查找功能相关的表格
print("\n=== 所有表格（查找功能相关） ===")
try:
    for i in range(1, doc.Tables.Count + 1):
        table = doc.Tables(i)
        if table.Rows.Count > 0:
            first_row = []
            try:
                for j in range(1, table.Rows(1).Cells.Count + 1):
                    cell_text = table.Rows(1).Cells(j).Range.Text.strip()
                    first_row.append(cell_text)
                first_row_text = ' '.join(first_row)
                print(f"\n表格 {i} (共 {table.Rows.Count} 行):")
                max_rows = min(20, table.Rows.Count)
                for row_idx in range(1, max_rows + 1):
                    row_text = []
                    try:
                        for col_idx in range(1, table.Rows(row_idx).Cells.Count + 1):
                            cell_text = table.Rows(row_idx).Cells(col_idx).Range.Text.strip()
                            row_text.append(cell_text)
                        print(row_text)
                    except Exception:
                        pass
                if table.Rows.Count > 20:
                    print(f"... 还有 {table.Rows.Count - 20} 行")
            except Exception:
                pass
except Exception as e:
    print(f"表格读取时出现错误: {e}")

# 提取完整文本并保存到 txt 文件
full_text = doc.Content.Text
output_file = '论文.txt'

with open(output_file, 'w', encoding='utf-8') as f:
    f.write(full_text)

print(f"\n=== 完整文档内容已保存到: {output_file} ===")
print(f"文档总长度: {len(full_text)} 字符")

# 关闭文档和 Word 应用
try:
    doc.Close()
    word.Quit()
except Exception:
    pass

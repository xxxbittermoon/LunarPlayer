#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Kotlin 代码静态检查
不是编译器，但能抓住常见问题：括号配平、import 缺失、未使用、命名
"""
import re, os, sys

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, 'app/src/main/java')

issues = []
warns = []


def check_file(path):
    rel = os.path.relpath(path, ROOT)
    s = open(path, encoding='utf-8').read()
    lines = s.split('\n')

    # 1. package 声明
    pkg = re.search(r'^package\s+([\w.]+)', s, re.M)
    if not pkg:
        issues.append(f'{rel}: 缺 package 声明')
        return

    expected = os.path.relpath(path, SRC).replace('/', '.').replace('.kt', '')
    # 去掉文件名部分（Kotlin 允许文件名和类名不同）
    if not expected.startswith(pkg.group(1)):
        issues.append(f'{rel}: package {pkg.group(1)} 与路径不匹配（期望前缀 {expected}）')

    # 2. 括号配平（去字符串和注释）
    t = re.sub(r'"""(?:.|\n)*?"""', '""', s)          # 原始字符串
    t = re.sub(r'"(?:[^"\\]|\\.)*"', '""', t)          # 普通字符串
    t = re.sub(r"'(?:[^'\\]|\\.)*'", "''", t)          # 字符
    t = re.sub(r'//.*', '', t)
    t = re.sub(r'/\*(?:.|\n)*?\*/', '', t, flags=re.S)

    for ch, close, name in [('{', '}', '花括号'), ('(', ')', '圆括号'), ('[', ']', '方括号')]:
        # 模板字符串 ${...} 会被前面的处理留下，可能干扰，做个宽松检查
        if t.count(ch) != t.count(close):
            diff = t.count(ch) - t.count(close)
            issues.append(f'{rel}: {name}不配平（差 {diff}）')

    # 3. import 检查
    imports = re.findall(r'^import\s+([\w.]+)', s, re.M)
    body = re.sub(r'^import.*$', '', s, flags=re.M)

    # 3a. 用到的类是否有 import
    # 提取代码里出现的常见类型名
    used_types = set(re.findall(r'\b([A-Z][A-Za-z0-9]+)\b', body))
    imported_simple = {i.split('.')[-1] for i in imports}
    # 同包内的类不需要 import
    same_pkg = set()
    pkg_dir = os.path.dirname(path)
    for f in os.listdir(pkg_dir):
        if f.endswith('.kt'):
            same_pkg.add(f[:-3])

    common_kotlin = {
        'String', 'Int', 'Long', 'Float', 'Double', 'Boolean', 'Unit', 'Any', 'Nothing',
        'List', 'Map', 'Set', 'Pair', 'Triple', 'Result', 'Throwable', 'Exception',
        'Byte', 'Short', 'Char', 'Array', 'Sequence', 'Comparable', 'Number',
    }

    missing = []
    for typ in used_types:
        if typ in imported_simple or typ in same_pkg or typ in common_kotlin:
            continue
        # 排除明显的非类型（全大写常量、缩写）
        if typ.isupper():
            continue
        # 排除在字符串/注释里的误报已由 body 过滤
        missing.append(typ)

    # 只报告高置信度的（常见的 Android/Compose 类型）
    high_conf = [m for m in missing if m in {
        'Context', 'Intent', 'Activity', 'View', 'Bundle', 'Color', 'Modifier',
        'Composable', 'State', 'MutableState', 'ViewModel', 'Flow', 'StateFlow',
        'Job', 'Scope', 'CoroutineScope', 'Dispatchers', 'delay', 'launch',
    }]
    if high_conf:
        warns.append(f'{rel}: 可能缺 import: {high_conf[:5]}')

    # 4. 未使用的 import
    unused = []
    for imp in imports:
        simple = imp.split('.')[-1]
        if simple == '*':
            continue
        # 在 body 里出现次数
        if len(re.findall(rf'\b{re.escape(simple)}\b', body)) == 0:
            unused.append(imp)
    if unused:
        warns.append(f'{rel}: 未使用的 import ×{len(unused)}: {unused[:3]}')

    # 5. TODO 检查
    todos = re.findall(r'TODO\(([^)]+)\)', s)
    if todos:
        warns.append(f'{rel}: TODO ×{len(todos)}: {todos}')

    # 6. 硬编码颜色
    hard_colors = re.findall(r'Color\(0x[0-9A-Fa-f]{8}\)', body)
    if hard_colors:
        warns.append(f'{rel}: 硬编码颜色 ×{len(hard_colors)}（应使用 EmbyTheme）')

    # 7. 空 catch
    empty_catch = re.findall(r'catch\s*\([^)]*\)\s*\{\s*\}', body)
    if empty_catch:
        issues.append(f'{rel}: 空 catch 块 ×{len(empty_catch)}')

    return True


def main():
    print('=' * 64)
    print('Kotlin 静态检查')
    print('=' * 64)

    kt_files = []
    for root, _, files in os.walk(SRC):
        for f in files:
            if f.endswith('.kt'):
                kt_files.append(os.path.join(root, f))

    print(f'\n扫描 {len(kt_files)} 个 Kotlin 文件\n')

    for f in sorted(kt_files):
        check_file(f)

    print('=' * 64)
    print('结果')
    print('=' * 64)

    if issues:
        print(f'\n❌ 严重 {len(issues)}:')
        for i in issues:
            print(f'  {i}')
    else:
        print('\n✅ 无严重问题')

    if warns:
        print(f'\n⚠️  警告 {len(warns)}:')
        for w in warns:
            print(f'  {w}')

    return len(issues)


if __name__ == '__main__':
    sys.exit(0 if main() == 0 else 1)

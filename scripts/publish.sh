#!/usr/bin/env bash
set -euo pipefail
if [[ $# -ne 1 ]]; then
  echo "用法: bash scripts/publish.sh https://github.com/<用户名>/personal-app-stack.git" >&2
  echo "先在 GitHub 网站创建一个【空的 Private 私有】仓库（不要初始化 README）。" >&2
  exit 2
fi
repo="$1"
if [[ "$repo" != https://github.com/*/*.git ]]; then
  echo "仅接受 GitHub HTTPS git 地址，避免推送到错误目标。" >&2
  exit 2
fi
if [[ -n "$(git status --porcelain)" ]]; then
  echo "存在未提交变动；请先审查/提交再推送。" >&2
  exit 1
fi
read -r -p "请确认 GitHub 仓库是 Private，且此操作不会覆盖任何现有数据。确认输入 PRIVATE: " answer
if [[ "$answer" != "PRIVATE" ]]; then echo '取消推送';exit 1;fi
if git remote get-url origin >/dev/null 2>&1;then
  echo '仓库已有 origin，拒绝自动覆盖，请手动检查 remote。' >&2;exit 1
fi
git remote add origin "$repo"
git push --set-upstream origin main
git push origin --tags
echo "推送完成。后续更新使用 feature 分支 + PR。"

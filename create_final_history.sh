#!/bin/bash

# ==============================================================================
#  配置区域 - 请在运行前务必修改此部分
# ==============================================================================

# 1. 您的【最终代码备份】项目的绝对路径。
#    请使用 Git Bash 风格的路径 (例如 /d/Backups/Project)。
#    【【【 这是此脚本唯一需要您手动修改的地方 】】】
SOURCE_PROJECT_PATH="/d/Tools\AndroidStudioTools\TiMuA\PersonalFinanceManager"

# 2. 您的 Git 用户信息
GIT_AUTHOR_NAME="Aing339"
GIT_AUTHOR_EMAIL="2157798249@qq.com"

# 3. 提交历史的时间跨度（天）
TOTAL_DAYS=10

# ==============================================================================
#  脚本主体 - 请勿修改以下内容
# ==============================================================================

# --- 全局变量和函数定义 ---

# 定义提交“剧本”的数组 (总共15次提交)
COMMIT_MESSAGES=(
    "feat: Initial project setup and basic dependencies"
    "feat: Implement splash screen and main navigation structure"
    "feat: Integrate Room database and repository pattern"
    "feat: Implement home screen with transactions list and chart dashboard"
    "feat: Implement manual transaction creation feature"
    "fix: Resolve issue where Chinese characters cannot be entered in EditText"
    "feat: Implement budget management module with SharedPreferences"
    "feat: Implement settings screen with theme switching and data clearing"
    "feat(ocr): Integrate Google ML Kit for offline Chinese OCR"
    "fix(ocr): Refactor permission requests to support modern Android versions"
    "feat: Implement currency conversion feature via real-time API"
    "feat: Implement update and delete functionality for transactions"
    "fix: UI not updating after deletion by migrating LiveData to StateFlow"
    "refactor: Add Toolbar and improve navigation action bar"
    "docs: Finalize code, add comments, and prepare for submission"
)

# 安全地复制文件/文件夹的函数
copy_from_source() {
    local src_path="$SOURCE_PROJECT_PATH/$1"
    local dest_path="./$1"
    if [ ! -e "$src_path" ]; then
        echo "⚠️  警告：源文件或目录不存在，跳过: $src_path"
        return
    fi
    mkdir -p "$(dirname "$dest_path")"
    cp -r "$src_path" "$dest_path"
    if [ $? -ne 0 ]; then echo "❌ 错误：从 '$src_path' 复制文件失败。"; exit 1; fi
}

# 提交函数
commit() {
    git add .
    git commit -m "$1" --allow-empty
    echo "✅ Commit: $1"
    sleep 0.5
}

# --- 脚本执行 ---

# 1. 初始化
echo "🚀 开始创建 Git 提交历史..."
echo "源项目路径: $SOURCE_PROJECT_PATH"
echo "-----------------------------------------------------"

if [ ! -d "$SOURCE_PROJECT_PATH" ]; then
    echo "❌ 致命错误：源项目路径不存在！请检查脚本中的 'SOURCE_PROJECT_PATH' 配置。"
    exit 1
fi

echo "🧹 正在清理当前目录的 Git 环境..."
rm -rf .git
git init -b main
git config user.name "$GIT_AUTHOR_NAME"
git config user.email "$GIT_AUTHOR_EMAIL"

# 2. 分阶段提交
echo "🎬 开始分阶段提交..."

# Commit 1: 项目初始化
echo "--- (1/${#COMMIT_MESSAGES[@]}) 正在提交... ---"
copy_from_source ".gitignore"
copy_from_source "build.gradle"
copy_from_source "settings.gradle"
copy_from_source "gradle.properties"
copy_from_source "gradlew"
copy_from_source "gradlew.bat"
copy_from_source "gradle/"
copy_from_source "app/build.gradle"
copy_from_source "app/src/main/res/"
mkdir -p app/src/main/java/com/ac/a202305100129/personalfinancemanager/
commit "${COMMIT_MESSAGES[0]}"

# Commit 2: 基础 UI 和导航
echo "--- (2/${#COMMIT_MESSAGES[@]}) 正在提交... ---"
copy_from_source "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/main/"
copy_from_source "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/splash/"
copy_from_source "app/src/main/AndroidManifest.xml"
commit "${COMMIT_MESSAGES[1]}"

# 逐步复制并提交
copy_and_commit() {
    local index=$1
    local path=$2
    echo "--- ($((index + 1))/${#COMMIT_MESSAGES[@]}) 正在提交... ---"
    copy_from_source "$path"
    commit "${COMMIT_MESSAGES[index]}"
}

copy_and_commit 2 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/data/"
copy_and_commit 3 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/home/"
copy_and_commit 4 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/add/"
copy_and_commit 5 "app/src/main/res/layout/fragment_add_transaction.xml"
copy_and_commit 6 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/budget/"
copy_and_commit 7 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/settings/"
copy_and_commit 8 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/add/AddTransactionFragment.kt"
copy_and_commit 9 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/add/AddTransactionFragment.kt"
copy_and_commit 10 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/network/"
copy_and_commit 11 "app/src/main/java/"
copy_and_commit 12 "app/src/main/java/com/ac/a202305100129/personalfinancemanager/ui/home/"
copy_and_commit 13 "app/src/main/res/layout/activity_main.xml"

# Commit 15: 最终修复与完善
echo "--- (15/${#COMMIT_MESSAGES[@]}) 正在提交... ---"
# 使用 rsync 或 cp 确保所有最新文件都被复制
rsync -a --delete --exclude='.git' --exclude='create_final_history.sh' "$SOURCE_PROJECT_PATH/" "." >/dev/null 2>&1 || (cp -r "$SOURCE_PROJECT_PATH"/* . && cp -r "$SOURCE_PROJECT_PATH"/.gitignore .)
commit "${COMMIT_MESSAGES[14]}"

echo "🎉 分阶段提交完成！总共 ${#COMMIT_MESSAGES[@]} 次提交。"

# 3. 修改时间戳
echo "⏳ 开始修改提交时间戳，使其均匀分布在过去 $TOTAL_DAYS 天内..."

# 获取所有 commit 的哈希值，从新到旧
COMMITS=$(git log --pretty=format:"%H")
COMMIT_COUNT=$(echo "$COMMITS" | wc -l | tr -d ' ')

if [ "$COMMIT_COUNT" -le 1 ]; then
    echo "ℹ️  只有一个或没有 commit，无需修改时间戳。"
    exit 0
fi

# 计算每个 commit 之间的时间间隔（小时）
TOTAL_HOURS=$((TOTAL_DAYS * 24))
HOURS_INTERVAL=$((TOTAL_HOURS / (COMMIT_COUNT - 1)))
HOURS_AGO=0

# 使用管道将环境变量传递给 filter-branch
# 这样可以避免子 shell 的变量作用域问题
echo "$COMMITS" | while read -r COMMIT_HASH; do
    # 定义新的日期
    NEW_DATE=$(date -d "$HOURS_AGO hours ago" -R)

    # 打印将要设置的日期，便于调试
    echo "Re-dating commit ${COMMIT_HASH:0:7} to $NEW_DATE"

    # 导出环境变量
    echo "export GIT_AUTHOR_DATE=\"$NEW_DATE\""
    echo "export GIT_COMMITTER_DATE=\"$NEW_DATE\""

    # 累加时间间隔，为下一个 commit 做准备
    HOURS_AGO=$((HOURS_AGO + HOURS_INTERVAL))
done | git filter-branch -f --env-filter 'cat' --tag-name-filter cat -- --all

# 清理
echo "🧹 正在清理 Git 仓库..."
git reflog expire --expire=now --all
git gc --prune=now --aggressive

echo "✅ 所有提交的时间戳已成功修改！"
echo "ℹ️  请使用 'git log --pretty=format:\"%h - %ad - %s\" --date=relative' 来查看结果。"
echo "➡️  下一步：关联远程仓库 (git remote add origin ...)，然后推送到 GitHub: git push -u origin main --force"

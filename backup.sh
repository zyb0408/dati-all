#!/bin/bash

# 数据库备份和恢复脚本
# 用于备份和恢复答题系统数据库

set -e

# 配置参数
CONTAINER_NAME="dati-mysql"
DATABASE_NAME="answer_system"
BACKUP_DIR="./backups"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
BACKUP_FILE="${BACKUP_DIR}/dati_backup_${TIMESTAMP}.sql"

# 创建备份目录
mkdir -p ${BACKUP_DIR}

# 显示帮助信息
show_help() {
    echo "数据库备份和恢复脚本"
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  backup    备份数据库"
    echo "  restore   恢复数据库（需要指定备份文件）"
    echo "  list      列出所有备份文件"
    echo "  help      显示此帮助信息"
    echo ""
    echo "示例:"
    echo "  $0 backup"
    echo "  $0 restore ./backups/dati_backup_20231011_120000.sql"
}

# 备份数据库
backup_database() {
    echo "开始备份数据库..."
    
    # 检查容器是否运行
    if ! docker ps | grep -q ${CONTAINER_NAME}; then
        echo "错误: 容器 ${CONTAINER_NAME} 未运行"
        exit 1
    fi
    
    # 执行备份
    docker exec ${CONTAINER_NAME} mysqldump -u root -pZyb6566103 --databases ${DATABASE_NAME} --routines --triggers --single-transaction > ${BACKUP_FILE}
    
    if [ $? -eq 0 ]; then
        echo "数据库备份成功: ${BACKUP_FILE}"
        echo "备份文件大小: $(du -h ${BACKUP_FILE} | cut -f1)"
    else
        echo "数据库备份失败"
        exit 1
    fi
}

# 恢复数据库
restore_database() {
    local backup_file=$1
    
    if [ -z "$backup_file" ]; then
        echo "错误: 请指定要恢复的备份文件"
        echo "用法: $0 restore <备份文件路径>"
        exit 1
    fi
    
    if [ ! -f "$backup_file" ]; then
        echo "错误: 备份文件不存在: $backup_file"
        exit 1
    fi
    
    echo "开始恢复数据库..."
    echo "备份文件: $backup_file"
    
    # 确认操作
    read -p "确定要恢复数据库吗？这将覆盖现有数据！(y/N): " confirm
    if [[ ! $confirm =~ ^[Yy]$ ]]; then
        echo "操作已取消"
        exit 0
    fi
    
    # 检查容器是否运行
    if ! docker ps | grep -q ${CONTAINER_NAME}; then
        echo "错误: 容器 ${CONTAINER_NAME} 未运行"
        exit 1
    fi
    
    # 恢复数据库
    docker exec -i ${CONTAINER_NAME} mysql -u root -pZyb6566103 < ${backup_file}
    
    if [ $? -eq 0 ]; then
        echo "数据库恢复成功"
    else
        echo "数据库恢复失败"
        exit 1
    fi
}

# 列出备份文件
list_backups() {
    echo "可用的备份文件:"
    if [ -d "${BACKUP_DIR}" ]; then
        ls -lh ${BACKUP_DIR}/dati_backup_*.sql 2>/dev/null || echo "暂无备份文件"
    else
        echo "备份目录不存在"
    fi
}

# 主程序
case "$1" in
    backup)
        backup_database
        ;;
    restore)
        restore_database "$2"
        ;;
    list)
        list_backups
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        echo "错误: 无效的选项"
        show_help
        exit 1
        ;;
esac
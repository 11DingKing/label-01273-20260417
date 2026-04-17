#!/bin/bash

# ============================================
# 企业级招聘系统 - 数据备份脚本
# 
# 功能：
# 1. MySQL 数据库备份
# 2. Redis 数据备份
# 3. 上传文件备份
# 4. 自动清理过期备份
# 5. 支持压缩和加密
# 
# 使用方法：
# ./backup.sh [full|db|redis|files] [--encrypt]
# 
# 定时任务配置（每天凌晨3点执行全量备份）：
# 0 3 * * * /path/to/backup.sh full
# ============================================

set -e

# ============================================
# 配置参数
# ============================================

# 备份存储目录
BACKUP_DIR="${BACKUP_DIR:-/opt/recruit/backups}"

# MySQL 配置
MYSQL_HOST="${MYSQL_HOST:-localhost}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-123456}"
MYSQL_DATABASE="${MYSQL_DATABASE:-recruit_db}"

# Redis 配置
REDIS_HOST="${REDIS_HOST:-localhost}"
REDIS_PORT="${REDIS_PORT:-6379}"
REDIS_PASSWORD="${REDIS_PASSWORD:-}"

# 上传文件目录
UPLOAD_DIR="${UPLOAD_DIR:-/opt/recruit/uploads}"

# 保留天数
RETENTION_DAYS="${RETENTION_DAYS:-30}"

# 日期标识
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_NAME="recruit_backup_${DATE}"

# 日志文件
LOG_FILE="${BACKUP_DIR}/logs/backup_${DATE}.log"

# ============================================
# 工具函数
# ============================================

log() {
    local level=$1
    shift
    local msg="[$(date '+%Y-%m-%d %H:%M:%S')] [$level] $*"
    echo "$msg" | tee -a "$LOG_FILE"
}

log_info() { log "INFO" "$@"; }
log_warn() { log "WARN" "$@"; }
log_error() { log "ERROR" "$@"; }

# 创建目录
init_dirs() {
    mkdir -p "${BACKUP_DIR}/db"
    mkdir -p "${BACKUP_DIR}/redis"
    mkdir -p "${BACKUP_DIR}/files"
    mkdir -p "${BACKUP_DIR}/logs"
    log_info "初始化备份目录完成"
}

# 检查依赖
check_dependencies() {
    local deps="mysqldump gzip"
    for dep in $deps; do
        if ! command -v "$dep" &> /dev/null; then
            log_error "缺少依赖: $dep"
            exit 1
        fi
    done
    log_info "依赖检查完成"
}

# ============================================
# 备份函数
# ============================================

# MySQL 数据库备份
backup_mysql() {
    log_info "开始 MySQL 数据库备份..."
    
    local backup_file="${BACKUP_DIR}/db/${BACKUP_NAME}.sql"
    local compressed_file="${backup_file}.gz"
    
    # 执行备份
    mysqldump \
        -h"${MYSQL_HOST}" \
        -P"${MYSQL_PORT}" \
        -u"${MYSQL_USER}" \
        -p"${MYSQL_PASSWORD}" \
        --single-transaction \
        --routines \
        --triggers \
        --events \
        --set-gtid-purged=OFF \
        "${MYSQL_DATABASE}" > "${backup_file}"
    
    # 压缩
    gzip "${backup_file}"
    
    local size=$(du -h "${compressed_file}" | cut -f1)
    log_info "MySQL 备份完成: ${compressed_file} (${size})"
    
    # 加密（如果启用）
    if [ "${ENCRYPT_BACKUP}" = "true" ]; then
        encrypt_file "${compressed_file}"
    fi
}

# Redis 数据备份
backup_redis() {
    log_info "开始 Redis 数据备份..."
    
    local backup_file="${BACKUP_DIR}/redis/${BACKUP_NAME}_dump.rdb"
    
    # 触发 BGSAVE
    if [ -n "${REDIS_PASSWORD}" ]; then
        redis-cli -h "${REDIS_HOST}" -p "${REDIS_PORT}" -a "${REDIS_PASSWORD}" BGSAVE
    else
        redis-cli -h "${REDIS_HOST}" -p "${REDIS_PORT}" BGSAVE
    fi
    
    # 等待备份完成
    sleep 5
    
    # 复制 RDB 文件
    local redis_rdb="/var/lib/redis/dump.rdb"
    if [ -f "${redis_rdb}" ]; then
        cp "${redis_rdb}" "${backup_file}"
        gzip "${backup_file}"
        local size=$(du -h "${backup_file}.gz" | cut -f1)
        log_info "Redis 备份完成: ${backup_file}.gz (${size})"
    else
        log_warn "未找到 Redis RDB 文件: ${redis_rdb}"
    fi
}

# 上传文件备份
backup_files() {
    log_info "开始上传文件备份..."
    
    if [ -d "${UPLOAD_DIR}" ]; then
        local backup_file="${BACKUP_DIR}/files/${BACKUP_NAME}_files.tar.gz"
        
        tar -czf "${backup_file}" -C "$(dirname ${UPLOAD_DIR})" "$(basename ${UPLOAD_DIR})"
        
        local size=$(du -h "${backup_file}" | cut -f1)
        log_info "文件备份完成: ${backup_file} (${size})"
    else
        log_warn "上传目录不存在: ${UPLOAD_DIR}"
    fi
}

# 文件加密
encrypt_file() {
    local file=$1
    local encrypted_file="${file}.enc"
    
    if [ -z "${BACKUP_ENCRYPTION_KEY}" ]; then
        log_warn "未设置加密密钥 BACKUP_ENCRYPTION_KEY，跳过加密"
        return
    fi
    
    openssl enc -aes-256-cbc -salt \
        -in "${file}" \
        -out "${encrypted_file}" \
        -pass "pass:${BACKUP_ENCRYPTION_KEY}"
    
    rm "${file}"
    log_info "文件已加密: ${encrypted_file}"
}

# ============================================
# 清理函数
# ============================================

cleanup_old_backups() {
    log_info "清理 ${RETENTION_DAYS} 天前的备份文件..."
    
    local deleted_count=0
    
    for dir in db redis files; do
        local full_path="${BACKUP_DIR}/${dir}"
        if [ -d "${full_path}" ]; then
            local count=$(find "${full_path}" -type f -mtime +${RETENTION_DAYS} | wc -l)
            find "${full_path}" -type f -mtime +${RETENTION_DAYS} -delete
            deleted_count=$((deleted_count + count))
        fi
    done
    
    # 清理日志文件
    find "${BACKUP_DIR}/logs" -type f -mtime +${RETENTION_DAYS} -delete 2>/dev/null || true
    
    log_info "清理完成，删除 ${deleted_count} 个过期文件"
}

# ============================================
# 恢复函数
# ============================================

restore_mysql() {
    local backup_file=$1
    
    if [ ! -f "${backup_file}" ]; then
        log_error "备份文件不存在: ${backup_file}"
        exit 1
    fi
    
    log_info "开始恢复 MySQL 数据库..."
    
    # 如果是压缩文件，先解压
    if [[ "${backup_file}" == *.gz ]]; then
        gunzip -k "${backup_file}"
        backup_file="${backup_file%.gz}"
    fi
    
    # 恢复数据
    mysql \
        -h"${MYSQL_HOST}" \
        -P"${MYSQL_PORT}" \
        -u"${MYSQL_USER}" \
        -p"${MYSQL_PASSWORD}" \
        "${MYSQL_DATABASE}" < "${backup_file}"
    
    log_info "MySQL 数据库恢复完成"
}

# ============================================
# 主程序
# ============================================

main() {
    local mode="${1:-full}"
    
    # 检查是否启用加密
    if [[ "$*" == *"--encrypt"* ]]; then
        ENCRYPT_BACKUP="true"
    fi
    
    log_info "=========================================="
    log_info "企业级招聘系统 - 数据备份"
    log_info "备份模式: ${mode}"
    log_info "备份目录: ${BACKUP_DIR}"
    log_info "=========================================="
    
    # 初始化
    init_dirs
    check_dependencies
    
    # 执行备份
    case "${mode}" in
        full)
            backup_mysql
            backup_redis
            backup_files
            ;;
        db)
            backup_mysql
            ;;
        redis)
            backup_redis
            ;;
        files)
            backup_files
            ;;
        restore)
            if [ -z "$2" ]; then
                log_error "请指定要恢复的备份文件"
                exit 1
            fi
            restore_mysql "$2"
            ;;
        *)
            echo "用法: $0 [full|db|redis|files|restore <file>] [--encrypt]"
            exit 1
            ;;
    esac
    
    # 清理过期备份
    cleanup_old_backups
    
    log_info "=========================================="
    log_info "备份任务完成"
    log_info "=========================================="
}

# 执行主程序
main "$@"

# 数据库脚本

| 文件 | 用途 |
|---|---|
| `schema.sql` | 完整表结构，唯一来源；新建空库时执行 |
| `migrations/NNN-*.sql` | 已有库的增量迁移，按编号顺序执行，每份只执行一次 |
| `migrations/NNN-*.rollback.sql` | 对应迁移的回滚 |

## 线上执行顺序

1. 备份：`mysqldump --databases exhibition > backup-<时间>.sql`（Docker 部署见 `deploy/README.md`）
2. 依次执行未执行过的迁移：`mysql exhibition < migrations/001-dates-and-create-time.sql`，再执行 `002-featured-and-consultant.sql`、`003-admin-account.sql`、`004-download-and-qrcode.sql`、`005-exhibition-structure-and-consultant-region.sql`、`006-exhibition-logo.sql`
3. 部署对应版本的后端、管理端、官网
4. 出问题时：先回退应用版本，再执行对应的 `.rollback.sql`

| 迁移 | Issue | 需要的应用版本 |
|---|---|---|
| 001-dates-and-create-time | #44 | 含 #44 的版本（展会改用 startDate / endDate） |
| 002-featured-and-consultant | #5 | 含 #5 的版本（只加字段和表，可重复执行，旧版也能运行） |
| 003-admin-account | #59 | 含 #59 的版本（只加表，可重复执行；没执行时新版后端能启动，但后台无法登录） |
| 004-download-and-qrcode | #36 | 含 #36 的版本（只加字段和表，可重复执行，旧版也能运行；新版必须先执行，否则联系信息接口报错） |
| 005-exhibition-structure-and-consultant-region | #55 | 含 #55 的版本（只加可空字段，可重复执行，旧版也能运行；新版必须先执行，否则展会、顾问接口报错） |
| 006-exhibition-logo | #73 | 含 #73 的版本（只加可空字段，可重复执行，旧版也能运行；新版必须先执行，否则展会接口报错） |

改表时：同时修改 `schema.sql`，并新增一份迁移和回滚。

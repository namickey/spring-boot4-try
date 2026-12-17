# エンジニアBlog - プロジェクト概要

## アプリケーション概要

**「エンジニアBlog」** - 記事の投稿・管理ができるシンプルなブログシステム

Spring Boot 4.0 を使った Web アプリケーション。
記事の管理に加えて、ログインとパスワード変更の機能を持つ。

---

## 技術スタック

| 役割 | 技術 |
|------|------|
| フレームワーク | Spring Boot 4.0.9 |
| 認証・認可 | Spring Security |
| テンプレートエンジン | Thymeleaf |
| 入力チェック | Bean Validation (spring-boot-starter-validation) |
| データアクセス | MyBatis (mybatis-spring-boot-starter) |
| DB | H2（開発・本番共通） |
| APサーバ | Tomcat(組み込み) |
| ビルド | Maven (Maven Wrapper / mvnw) |
| Java | Java 21 |

---

## 機能一覧

### 記事管理

- 記事一覧表示
- 記事詳細表示
- 記事投稿（ログイン必須）
- 記事編集・削除（ログイン必須、楽観排他あり）

### ログイン

- ログイン・ログアウト
- ログインに3回失敗するとアカウントをロック（1分で自動解除）
- ヘッダーに前回のログイン日時を表示

### パスワード変更

- 現在のパスワードの確認
  - 3回間違えるとロックして強制ログアウト
- 新しいパスワードのルール
  - 4〜30文字
  - 英小文字・英大文字・数字のうち2種類以上
  - 現在のパスワードと同じものは不可
  - 直近3件の履歴にあるパスワードは不可
- 初期パスワードのユーザー（`password_init = 1`）は、変更するまで他の画面を使えない
- 変更後、同じユーザーの他のセッションを無効化
- 楽観排他あり

### ユーザー管理（管理者のみ）

- 管理者は `roles` に `ADMIN` を持つユーザー
- ユーザー一覧表示
- パスワード初期化
  - 仮パスワードを自動生成し、完了画面に一度だけ表示
  - ロックを解除し、`password_init = 1` にする
  - 対象ユーザーのすべてのセッションを無効化
  - 自分自身は初期化できない
  - 楽観排他あり

---

## 画面一覧

```
/ .......................... 記事一覧
/articles/{id} ............. 記事詳細
/articles/new .............. 記事投稿フォーム
/articles/{id}/edit ........ 記事編集フォーム
/login ..................... ログイン
/account/password/edit ..... パスワード変更
/admin/users ............... ユーザー一覧（管理者のみ）
/admin/users/{username}/password-reset ... パスワード初期化の確認・完了（管理者のみ）
```

---

## データモデル

```
articles
accounts
password_historys
```

---

## データアクセス方針（MyBatis）

- Mapper インターフェース + SQL で実装
- DDL は `src/main/resources/schema-all.sql` で管理
- 初期データは `src/main/resources/data-all.sql` で管理
- SQL は XML マッパー (`src/main/resources/mapper/*.xml`) で記述

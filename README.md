# spring-boot4-try

Spring Boot 4.0 を使ったシンプルなブログシステム「エンジニアBlog」です。
記事の一覧表示・詳細表示・投稿・編集・削除ができます。
ログインとパスワード変更の機能があり、記事の投稿・編集・削除にはログインが必要です。

## 技術スタック

- Spring Boot 4.0.9
- Spring Security
- Thymeleaf
- Bean Validation
- MyBatis (mybatis-spring-boot-starter)
- H2 Database (組み込み)
- Tomcat (組み込み)
- Maven (Maven Wrapper)
- Java 21

## 必要環境

- Java 21

Maven はリポジトリに含まれる Maven Wrapper (`mvnw` / `mvnw.cmd`) を使うため、別途インストールは不要です。
データベースは組み込み型H2DBを使うため、別途インストールは不要です。
APサーバは組み込み型Tomcatを使うため、別途インストールは不要です。

## 起動方法

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

起動後、以下の URL にアクセスします。

- アプリ本体: http://localhost:8080/
- H2 コンソール（開発用。ログイン不要で開けます）: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/blog;AUTO_SERVER=TRUE`
  - ユーザー名: `sa`
  - パスワード: (空欄)

起動のたびに、`schema-all.sql` でテーブルを作り直し、`data-all.sql` のサンプルデータを投入します。
そのため、画面から登録・変更した内容は、再起動すると消えます。
データベースのファイルは `./data/blog.mv.db` です（`.gitignore` 対象）。

## ログイン用アカウント

| ユーザー名 | 用途 |
|------------|------|
| `root` | 管理者のアカウント（ユーザー管理が使える） |
| `user` | 通常のアカウント |
| `a` | 初期パスワードのアカウント（ログイン後、パスワードの変更が必要） |

パスワードは、`data-all.sql` に BCrypt のハッシュで登録しています。

## 画面一覧

| パス | 内容 |
|------|------|
| `/` | 記事一覧 |
| `/articles/{id}` | 記事詳細 |
| `/articles/new` | 記事投稿フォーム（要ログイン） |
| `/articles/{id}/edit` | 記事編集フォーム（要ログイン） |
| `/login` | ログイン |
| `/account/password/edit` | パスワード変更（要ログイン） |
| `/admin/users` | ユーザー一覧（管理者のみ） |
| `/admin/users/{username}/password-reset` | パスワード初期化の確認・完了（管理者のみ） |

## ログインとパスワードの仕様

- ログインに3回失敗すると、アカウントをロックします。ロックは1分で自動的に解除されます。
- パスワード変更画面で、現在のパスワードを3回間違えた場合もロックし、ログアウトします。
- 新しいパスワードは4〜30文字で、英小文字・英大文字・数字のうち2種類以上を使います。
- 現在のパスワードと、直近3件の履歴にあるパスワードは使えません。
- パスワードを変更すると、別ブラウザからも複数で同時ログイン中の場合には、別ブラウザはログアウトされます。
- 管理者は、ユーザーのパスワードを初期化できます。仮パスワードは完了画面に一度だけ表示し、そのユーザーは次のログインでパスワードの変更が必要です。

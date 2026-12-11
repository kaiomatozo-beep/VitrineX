# VitrineX — Autenticação de usuário

Escopo desta etapa: **somente login** (tela de login, página `/inicio` protegida e logout).
Stack: Java 17, Spring Boot 3, Maven, Spring Security, Spring Data JPA, Thymeleaf, MySQL (XAMPP), HTML/CSS/JS puro e BCrypt.

## Credenciais de demonstração

| Campo  | Valor                  |
|--------|------------------------|
| E-mail | `usuario@vitrinex.com` |
| Senha  | `123456`               |

O usuário é criado automaticamente na primeira execução (e não é duplicado nas seguintes). A senha é gravada com BCrypt.

## 1. Instalar ou verificar o Java 17

No terminal (Prompt de Comando, PowerShell ou Terminal):

```
java -version
```

A saída deve mostrar a versão 17 ou superior (por exemplo, `openjdk version "17.0.x"`). Se o comando não existir ou a versão for menor que 17, instale o JDK 17 (Eclipse Temurin, em https://adoptium.net) e abra um novo terminal.

## 2. Iniciar o XAMPP

1. Abra o **XAMPP Control Panel**.
2. Clique em **Start** em **MySQL** (obrigatório).
3. **Apache** só é necessário para usar o phpMyAdmin pelo navegador. O Spring Boot **não** depende do Apache.

## 3. Abrir o phpMyAdmin

Com Apache e MySQL ligados, acesse http://localhost/phpmyadmin.

## 4. Criar o banco de dados

1. No phpMyAdmin, abra a aba **SQL**.
2. Cole o conteúdo de `database/criar-banco.sql`:

```sql
CREATE DATABASE IF NOT EXISTS vitrinex
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE vitrinex;
```

3. Clique em **Executar**. A tabela `usuarios` será criada automaticamente pelo Hibernate quando a aplicação iniciar.

## 5. Importar no Spring Tool Suite (STS)

1. Extraia o `vitrinex-login.zip`.
2. No STS: **File > Import > Maven > Existing Maven Projects**.
3. Em *Root Directory*, selecione a pasta `vitrinex` extraída e clique em **Finish**.
4. Aguarde o download das dependências (barra de progresso no canto inferior direito).

## 6. Abrir no VS Code

1. Instale a extensão **Extension Pack for Java** e a **Spring Boot Extension Pack**.
2. **File > Open Folder...** e selecione a pasta `vitrinex`.
3. Aguarde o VS Code importar o projeto Maven.

## 7. Atualizar as dependências Maven

- **STS:** botão direito no projeto > **Maven > Update Project...** > marque *Force Update of Snapshots/Releases* > **OK**.
- **VS Code:** paleta de comandos (`Ctrl+Shift+P`) > **Java: Clean Java Language Server Workspace**, ou clique em *Reload* ao lado do `pom.xml`.
- **Terminal (com Maven instalado):** `mvn clean install -DskipTests`.

## 8. Executar

- **STS:** botão direito no projeto > **Run As > Spring Boot App**.
- **VS Code:** abra `VitrinexApplication.java` e clique em **Run** acima do método `main`.
- **Terminal (com Maven instalado):** `mvn spring-boot:run`.

## 9. Acessar

http://localhost:8080/login

## 10. Testar o login válido

Informe `usuario@vitrinex.com` e `123456`. Você deve ser levado a `/inicio`, que mostra "Login realizado com sucesso", seu nome/e-mail e o botão **Sair**.

## 11. Testar erros

- **Senha incorreta:** `usuario@vitrinex.com` com outra senha.
- **E-mail inexistente:** `outro@vitrinex.com` com qualquer senha.

Nos dois casos aparece exatamente "E-mail ou senha inválidos" (sem dizer qual dos dois está errado).

Outros testes: deixar campos vazios (mensagem pedindo o preenchimento), acessar `http://localhost:8080/inicio` sem estar logado (redireciona para `/login`) e clicar em **Sair** (volta para `/login` com mensagem de confirmação).

## 12. MySQL com senha ou porta diferente

Edite `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3307/vitrinex?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo
spring.datasource.username=root
spring.datasource.password=SUA_SENHA
```

Troque `3307` pela porta do seu MySQL (o XAMPP mostra a porta no painel) e `SUA_SENHA` pela senha configurada. Não envie sua senha real para o GitHub.

## 13. Erros comuns

- **Porta 8080 ocupada** (`Port 8080 was already in use`): feche o outro programa que usa a porta ou adicione `server.port=8081` no `application.properties` e acesse `http://localhost:8081/login`.
- **MySQL desligado** (`Communications link failure` / `Connection refused`): inicie o MySQL no XAMPP e confira a porta.
- **Banco inexistente** (`Unknown database 'vitrinex'`): execute o passo 4.
- **Acesso negado** (`Access denied for user 'root'@'localhost'`): ajuste usuário e senha conforme o passo 12.
- **Erro de versão do Java** (`release version 17 not supported`): configure o JDK 17 no STS (*Window > Preferences > Java > Installed JREs*) ou no VS Code (`java.configuration.runtimes`).

## Testes automatizados

```
mvn test
```

Os testes usam Spring Boot Test + Spring Security Test com o repositório simulado (mock), então **não precisam do MySQL**. Cobrem: `/inicio` anônimo redireciona para login, `/login` público, e-mail inexistente e senha incorreta (`/login?erro=true`), login válido, usuário inativo, campos vazios e e-mail inválido, página inicial autenticada e logout.

## Estrutura

```
src/main/java/com/vitrinex/
  VitrinexApplication.java
  config/      SecurityConfig, DadosIniciaisConfig, CamposObrigatoriosFilter
  controller/  LoginController
  model/       Usuario
  repository/  UsuarioRepository
  service/     UsuarioDetailsService
src/main/resources/
  static/css/  login.css, inicio.css
  static/js/   login.js
  templates/   login.html, inicio.html
  application.properties
database/criar-banco.sql
```

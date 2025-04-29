# ⚖️ Sistema de Advocacia em JavaFX

Este projeto é uma aplicação desktop feita com **JavaFX** e conexão com **MySQL**, simulando um sistema para um escritório de advocacia. 

---

## 🎯 Funcionalidades

- 🔐 Login com diferentes perfis: **cliente**, **advogado** e **administrador**
- 📝 Cadastro de usuários
- 📑 Solicitação de processos pelos clientes
- ✅ Aceitação de processos pelos advogados
- 🛠️ Administração de usuários pelo perfil "admin"

---

## 🚀 Tecnologias Utilizadas

- ✅ Java 17+
- 🎨 JavaFX
- 🛠️ Scene Builder
- 🗃️ MySQL + JDBC

---

## 💻 Como rodar o projeto

### ✅ Pré-requisitos

- VS Code com extensões para Java
- JavaFX SDK 17 ou superior
- MySQL Server instalado e rodando

### 📥 Passo a passo

1. Clone o repositório:

``` Bash

   git clone https://github.com/PedroFreitas00/advocacia-javafx.git


```

2. Abra o projeto no VS Code.

3. Certifique-se de que os .jar do JavaFX e do MySQL Connector estão na pasta lib/.

4. O arquivo .vscode/settings.json já está configurado para carregar todos os .jar automaticamente.

5. Importe o banco de dados:

Abra o MySQL Workbench (ou outro cliente MySQL), importe o arquivo advocacia.sql incluído no projeto localizado na pasta Banco_Dados.
O script cria: O banco de dados advocacia, as tabelas necessárias e um usuário admin padrão que será usado somente para a criação de outro admin e poderá ser excluido caso deseje

6. Execute a classe App.java

👨‍💻 Autor  
Pedro Henrique – [@PedroFreitas00](https://github.com/PedroFreitas00)
🔗 [LinkedIn](https://www.linkedin.com/in/pedro-henrique-paranhos-freitas-4342a2301)
# Instruções para executar (TrabalhoFinalLabSoftware)

## Requisitos

Instale o JDK 17 ou superior e o MySQL 8 ou superior. Configure o `JAVA_HOME` para apontar para o JDK e adicione a pasta `bin` do JDK ao `Path` do Windows.

## Preparar o banco

Abra os arquivos abaixo no MySQL Workbench e execute-os nesta ordem:

1. `sql/01_criacao.sql`
2. `sql/02_carga_inicial.sql`

O primeiro arquivo apaga e recria o banco `museu_noticias`. Se já houver dados que queira manter, faça uma cópia antes de executá-lo.

## Configurar a conexão

Na pasta principal do projeto, copie `db.properties.example` com o nome `db.properties`. Abra esse arquivo e informe o usuário e a senha do seu MySQL. O arquivo `db.properties` é local e não deve ser enviado ao GitHub.

## Iniciar o programa

Abra o projeto no IntelliJ IDEA. Ao lado do botão Run, escolha a configuração `Museu Treze de Maio` e clique no triângulo verde.

Se a configuração não aparecer, atualize o projeto pelo painel Maven. Confira também se o Project SDK e o JDK do Maven Runner estão configurados com JDK 17 ou superior.

Pelo PowerShell, na pasta do projeto, execute:

```powershell
.\mvnw.cmd compile javafx:run
```

## Contas de demonstração

Administrador: admin@museu.com, senha admin123

Editor: editor@museu.com, senha editor123

Leitor: leitor@museu.com, senha leitor123

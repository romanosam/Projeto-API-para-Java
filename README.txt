☕ Projeto Java

Este é um projeto desenvolvido em Java, utilizando Maven para gerenciamento de dependências e automação de build.

O objetivo deste projeto é executar a aplicação a partir da classe principal, permitindo sua execução via terminal ou IDE.

📌 Tecnologias Utilizadas

Java (JDK 17 ou superior recomendado)

Maven

VS Code / IntelliJ IDEA / Eclipse

Git (opcional)

🚀 Como Executar o Projeto
🔹 1. Pré-requisitos

Antes de executar, verifique se você possui instalado:

Java JDK 17 ou superior

Maven

Para verificar se está tudo instalado corretamente, execute no terminal:

java -version
javac -version
mvn -version

Se todos retornarem versões instaladas, você está pronto para continuar.

🔹 2. Clonar o Repositório

Se estiver usando Git:

git clone https://github.com/seu-usuario/seu-repositorio.git
cd seu-repositorio

Ou faça download do arquivo ZIP e extraia na sua máquina.

🔹 3. Executar com Maven

Certifique-se de estar na pasta onde está localizado o arquivo pom.xml.

Execute:

mvn clean install

Depois execute o projeto com:

mvn exec:java

Se for um projeto Spring Boot:

mvn spring-boot:run
🛠 Executando pela IDE
▶ VS Code

Abra a pasta do projeto.

Instale a extensão Extension Pack for Java.

Abra a classe que contém o método:

public static void main(String[] args)

Clique em Run ou pressione F5.

▶ IntelliJ IDEA

Abra o projeto.

Aguarde a indexação.

Localize a classe principal.

Clique com o botão direito → Run.

▶ Eclipse

Import → Existing Maven Projects.

Selecione a pasta do projeto.

Clique com botão direito na classe principal.

Run As → Java Application.

📦 Gerando Arquivo Executável (.jar)

Para gerar o arquivo executável:

mvn clean package

O arquivo será gerado na pasta:

target/

Para executar o arquivo gerado:

java -jar nome-do-arquivo.jar
📂 Estrutura do Projeto
Projeto Java/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│
├── target/
├── pom.xml
└── README.md
🧪 Como Utilizar Após Executar

Dependendo do tipo da aplicação:

✔ Aplicação de Console

A interação ocorre via terminal.

Siga as instruções exibidas na tela.

Digite as entradas solicitadas.

✔ Aplicação Web

Após iniciar, acesse no navegador:

http://localhost:8080
✔ Aplicação com Interface Gráfica

Uma janela será aberta para interação.

Utilize os botões e campos disponíveis.

🧹 Limpando o Projeto

Para limpar arquivos compilados:

mvn clean
📖 Possíveis Problemas
Erro: "MissingProjectException"

Você não está na pasta onde está o pom.xml.

Erro: "mvn not recognized"

O Maven não está instalado ou não está configurado no PATH.

👨‍💻 Autor

Samuel Romano de Almeida

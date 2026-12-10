# Gerenciador de Mídias

Projeto acadêmico em Java para cadastrar e organizar filmes, livros e músicas em uma interface desktop Swing. O código permite filtrar e ordenar itens, trabalhar com arquivos locais e salvar a lista em `midias.csv`.

## Estrutura

- `src/model/`: tipos de mídia.
- `src/controller/Gerenciador.java`: lista, busca, persistência CSV e leitura de metadados.
- `src/view/`: interface Swing e tema.

A leitura de metadados usa PDFBox para PDF e JAVE para áudio e vídeo. O repositório não inclui um arquivo de build com essas dependências; configure-as no projeto antes de compilar em uma IDE Java.

O arquivo CSV usa ponto e vírgula como separador e não trata campos que contenham esse caractere. É um projeto de estudo, sem testes automatizados configurados no repositório.

Contribuições indicadas no código: Lucas Lino, Ryan Henrique e Marco Miguel Borba.

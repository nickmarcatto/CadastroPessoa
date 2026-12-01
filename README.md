- CadastroPessoa – Produtos e Vendas

Trabalho prático de Programação I – 2026/02  
Sistemas de Informação – UEMG, Unidade Passos

- Integrantes

| Nome: | conribuição: 
| Pedro Kaminski | Realização das pesquisas e testes do trabalho no ambiente 
| Nickolas Marcatto | Montagem geral do trabalho e commits 

- Sobre o trabalho

O projeto é uma continuação do sistema CadastroPessoa utilizado nas aulas de Programação I. Além do cadastro de pessoas físicas e jurídicas, o sistema passa a permitir o cadastro de produtos e o registro de vendas, utilizando Java Swing e MySQL.

A ideia é que cada produto tenha uma pessoa jurídica como fornecedora e que as vendas sejam realizadas para clientes cadastrados como pessoas físicas. O estoque é atualizado automaticamente ao finalizar uma venda.

- Funcionalidades

- Cadastro, consulta, alteração e exclusão de pessoas e produtos.
- Seleção do fornecedor no cadastro de produtos.
- Seleção do cliente e inclusão ou remoção de itens na venda.
- Cálculo automático do total da venda.
- Verificação da quantidade disponível em estoque.
- Gravação da venda, dos itens e da baixa de estoque em uma única transação.
- Bloqueio da exclusão de produtos já vendidos e de pessoas com registros vinculados.

- Tecnologias utilizadas

- Java (JDK 18 ou superior).
- Java Swing para as interfaces.
- MySQL Server 8.0.16 ou superior.
- JDBC para a comunicação com o banco de dados.
- Apache NetBeans e Ant.
- Git e GitHub para o versionamento.

- Organização do projeto

| Classe ou arquivo | Finalidade |
| --- | --- |
| Produto | Dados do produto e seu fornecedor. |
| Venda | Dados do cliente e itens da venda. |
| ItemVenda | Produto, quantidade, valor unitário e subtotal. |
| ProdutoDAO | Operações de cadastro de produtos no banco. |
| VendaDAO | Registro da venda e atualização do estoque. |
| TelaCadProduto | Interface de cadastro de produtos. |
| TelaVenda | Interface de vendas. |
| TelaPrincipal | Menu de acesso às funcionalidades. |
| banco_dados.sql | Script completo do banco de dados. |
| atualizar_banco.sql | Script das novas tabelas para quem já possui o banco. |

- Como executar

1. Baixe ou clone o repositório e abra o projeto no NetBeans.
2. Inicie o servidor MySQL. A conexão padrão utiliza `localhost:3306`, banco `cadastro_pessoa`, usuário `root` e senha vazia.
3. Caso necessário, configure o usuário e a senha pelas variáveis de ambiente `MYSQL_USER` e `MYSQL_PASSWORD` antes de abrir o NetBeans. Não publique credenciais reais no repositório.
4. Se o banco já existir, execute o arquivo `atualizar_banco.sql` no MySQL Workbench. Caso contrário, o sistema tenta criar o banco automaticamente a partir de `banco_dados.sql`.
5. Execute a opção **Clean and Build** e, em seguida, pressione F6 para iniciar o sistema.
6. Cadastre uma pessoa física e uma pessoa jurídica pelo menu Arquivo. Depois, utilize o menu Negócios para cadastrar produtos e realizar vendas.

O driver JDBC acompanha o projeto na pasta `src/lib`.

- Controle de estoque

Ao adicionar um produto à venda, o sistema verifica se a quantidade solicitada está disponível, considerando também os itens que já foram adicionados. Na finalização, o banco verifica o estoque novamente. Se alguma operação falhar, é realizado um rollback para evitar que a venda seja registrada parcialmente.

O preço unitário de cada item é armazenado no momento da venda, de modo que alterações posteriores no preço do produto não modifiquem o histórico da venda.

- Testes

Para conferir o funcionamento, é possível cadastrar um produto com preço de R$ 12,50 e estoque de 10 unidades. Ao vender duas unidades, o total deve ser de R$ 25,00 e o estoque deve passar para oito unidades. Uma tentativa de venda acima da quantidade disponível deve ser bloqueada.

A compilação e os testes das classes de modelo foram verificados. A execução completa com MySQL ainda precisa ser validada em um ambiente com o servidor instalado.

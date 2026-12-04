# Oscar App - Votação da Academia

Aplicativo Android nativo desenvolvido em Kotlin para a disciplina *Desenvolvimento Para Dispositivos Móveis*, que permite votar no melhor filme e no melhor diretor da premiação do Oscar. A autenticação, a geração de token e o registro dos votos são feitos pelo **Sistema Central**, um backend REST em Java (Spring Boot) com banco PostgreSQL, disponível em [sistema-central-oscar](https://github.com/Renan01010/sistema-central-oscar).

## Integrantes do Grupo
- *Lucas Labendzs*  
  GRR20245121
- *João Alberto François*  
  GRR20211640
- *Kauan Calegari*  
  GRR20243595
- *Renan Teles de Oliveira*  
  GRR20246258


## Funcionalidades
- *Tela de Login (MainActivity):*
  - Solicita usuário e senha e valida se os campos foram preenchidos antes de enviar a requisição.
  - Autentica no Sistema Central e recebe o ID do usuário e o token de votação (número de 0 a 100).
  - Exibe um ProgressBar durante a requisição e mensagens claras em caso de credenciais inválidas ou falha de conexão.
- *Boas-vindas (BoasVindasActivity):*
  - Mostra o token de votação gerado no login.
  - Oferece navegação para votar em filme, votar em diretor, confirmar o voto e sair (que encerra a sessão).
- *Listar Filmes (FilmesActivity):*
  - Exibe em uma lista (RecyclerView) os filmes indicados, com pôster, nome e gênero.
  - Carrega a lista de um servidor externo e as imagens com Picasso.
- *Detalhes do Filme (DetalhesFilmeActivity):*
  - Apresenta o pôster, o nome e o gênero do filme selecionado.
  - Permite escolher o filme como voto, guardando a escolha localmente na sessão até a confirmação.
- *Votar em Diretor (DiretoresActivity):*
  - Lista os diretores indicados em um RadioGroup e permite escolher um deles.
  - Mantém marcada a escolha anterior ao voltar para a tela.
- *Confirmar Voto (ConfirmarVotoActivity):*
  - Mostra o resumo do filme e do diretor escolhidos.
  - Valida se ambos foram selecionados e se o token digitado é um número entre 0 e 100.
  - Envia o voto ao Sistema Central e traduz as mensagens de erro (token inválido, token já utilizado, usuário que já votou) para textos claros.
  - Após a confirmação, bloqueia qualquer alteração no voto.

## Integração com o Sistema Central
O aplicativo consome exclusivamente a API REST do Sistema Central por HTTPS, enviando e recebendo JSON. O acesso ao banco de dados é responsabilidade apenas do backend.

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/api/usuarios/cadastrar` | Cria um usuário (senha armazenada com hash BCrypt) |
| POST | `/api/auth/login` | Autentica e gera o token de votação |
| POST | `/api/votos/votar` | Registra o voto (`usuarioId`, `valorToken`, `filmeId`, `diretorId`) |

Regras de validação do voto aplicadas pelo backend:
- O usuário precisa existir e o token deve pertencer a ele.
- Cada token só pode ser usado uma vez.
- Cada usuário pode votar apenas uma vez.

A lista de filmes e de diretores é obtida de um servidor externo (`filme.json` e `diretor.json`), separado do Sistema Central.

## Tecnologias Utilizadas
- *Linguagem:* Kotlin
- *Plataforma:* Android Nativo (XML / ConstraintLayout / Material Components)
- *Consumo de API:* Retrofit 2 + Gson
- *Carregamento de Imagens:* Picasso
- *Assincronismo:* Kotlin Coroutines (lifecycleScope)
- *Backend:* Java 21, Spring Boot, Spring Security (BCrypt), Spring Data JPA e PostgreSQL
- *Hospedagem do Backend:* Railway (Docker)

## Estrutura do Projeto
```text
app/src/main/java/com/example/oscarapp/
├── MainActivity.kt             # Tela de login e autenticação no Sistema Central
├── BoasVindasActivity.kt       # Tela inicial da sessão com token e menu de votação
├── FilmesActivity.kt           # Tela de listagem dos filmes indicados
├── FilmeAdapter.kt             # Adapter do RecyclerView de filmes
├── DetalhesFilmeActivity.kt    # Tela de detalhes e escolha do filme
├── DiretoresActivity.kt        # Tela de escolha do diretor
├── ConfirmarVotoActivity.kt    # Tela de confirmação e envio do voto
├── SessaoVotacao.kt            # Estado da sessão (usuário, token, filme e diretor escolhidos)
├── RetrofitClient.kt           # Configuração do Retrofit e da URL base do Sistema Central
├── OscarAppService.kt          # Interface de endpoints (Sistema Central e listas externas)
├── ErroUtil.kt                 # Tradução das mensagens de erro retornadas pelo servidor
├── LoginRequest.kt             # Modelo de requisição de login
├── LoginResponse.kt            # Modelo de resposta do login (usuário e token)
├── VotoRequest.kt              # Modelo de requisição de voto
├── VotoResponse.kt             # Modelo de resposta/erro do voto
├── Filme.kt                    # Modelo de dados de filme
└── Diretor.kt                  # Modelo de dados de diretor
```

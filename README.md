# Estacionamento - Backend

Requisitos: JDK 17+, Maven (ou o Maven embutido do IntelliJ) e MySQL 8.

## Rodar
    mvn spring-boot:run                                      # com MySQL
    mvn spring-boot:run -Dspring-boot.run.profiles=dev       # sem MySQL (H2 em memória)
    mvn test

Variáveis: DB_USER, DB_PASSWORD, BASE_URL, API_KEY.
Para celulares na mesma rede: BASE_URL=http://IP_DO_SEU_PC:8080

## Preços (tabela "tarifas")
| Tipo | A cada 30 min ou fração | Diária 24h |
|---|---|---|
| CARRO | 4,00 | 40,00 |
| MOTO | 2,00 | 20,00 |
| CAMINHONETE | 4,00 | 40,00 |

Os valores iniciais são inseridos na primeira execução. Para mudar um preço (MySQL):

    UPDATE tarifas SET valor_fracao = 5.00 WHERE tipo = 'CARRO';

## API (todas exigem o cabeçalho X-API-KEY)
| Método | Rota | Corpo |
|---|---|---|
| POST | /api/tickets/entrada | {"placa":"EJG-2B29","tipo":"Carro","modelo":"Renault Duster"} |
| GET  | /api/tickets/{codigo} | |
| GET  | /api/tickets/abertos | |
| POST | /api/tickets/{codigo}/saida | {"formaPagamento":"CREDITO","valorConfirmado":10.00} |

Página pública do cliente: GET /ticket/{codigo}

Erros: 400 campos inválidos, 401 chave errada, 404 ticket inexistente, 409 regra de negócio
(mensagem no campo "detail").

## Teste rápido
    curl -X POST http://localhost:8080/api/tickets/entrada \
      -H "X-API-KEY: troque-esta-chave" -H "Content-Type: application/json" \
      -d '{"placa":"EJG-2B29","tipo":"Carro","modelo":"Renault Duster"}'

      POWERSHELL:
      CONECTAR PROJETO:
      $h = @{ "X-API-KEY" = "sua-chave" }
      CRIAR TICKET:
      $t = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/tickets/entrada" -Headers $h -ContentType "application/json" -Body '{"placa":"ABC1D23","tipo":"Carro","modelo":"Renault Duster"}'

    ABRIR PAGINA:
    Start-Process $t.ticketUrl

    Registrar a saída com pagamento:

    $c = Invoke-RestMethod -Uri "http://localhost:8080/api/tickets/$($t.codigo)" -Headers $h

    $pagamento = @{ formaPagamento = "CREDITO"; valorConfirmado = $c.valor } | ConvertTo-Json

    Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/tickets/$($t.codigo)/saida" -Headers $h -ContentType "application/json" -Body $pagamento
      
## No app Android
- O QR Code deve conter o campo `ticketUrl` da resposta.
- Na saída, o código é o último trecho da URL lida: Uri.parse(texto).getLastPathSegment()
- Envie o cabeçalho X-API-KEY em todas as chamadas (Interceptor do OkHttp).
- Com http:// em testes, o Android exige liberar tráfego sem criptografia. Em produção use HTTPS.

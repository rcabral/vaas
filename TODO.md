# TODO - Checklist de Produção (VaaS)

Este documento foi criado para guiar e orientar os próximos desenvolvedores que atuarão no projeto **Validation as a Service (VaaS)**. A fundação de arquitetura, banco de dados relacional e design de componentes baseados no Quarkus já está sólida. 

Abaixo estão os débitos e funcionalidades essenciais que precisam ser priorizados e implementados antes de levar este projeto para o ambiente de Produção.

## 1. Implementação Padrão das Regras de Validação (Business Logic)
Atualmente as estratégias de validações herdam a interface `Validation`, mas grande parte possui apenas stubs. Precisam ser codificadas as integrações reais  para as seguintes classes do pacote `br.gov.serpro.vaas.validation`:

- [ ] **FacialValidation**: Lógica para integração com o RECFACIAL.
- [ ] **FacialWithLivenessValidation**: Lógica para integração com o LIVENESS e com RECFACIAL.
- [ ] **DigitalValidation**: Lógica para integração com o RECDIGITAIS.
- [ ] **QRCodeValidation**: Lógica para integração com o VIODECODER.

## 2. Segurança - Autenticação e Autorização
- [ ] Implementar uso do PLIN.
- [x] Incluir o clientId no contexto da aplicação através da classe `ClientContext` do pacote `br.gov.serpro.vaas.security`.

## 3. Telemetria e Observabilidade
- [ ] Adicionar logs.
- [ ] Incluir agente de monitoramento. 

## 4. Integração e Entrega Contínua (CI/CD)
O projeto carece de pipelines para deploys automatizados:
- [ ] Criar arquivo `.gitlab-ci.yml`.




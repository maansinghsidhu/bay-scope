# Política de Privacidade do BayScope

**Data de Vigência:** Dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**Contato:** maanindersinghsidhu@gmail.com  
**ID do Pacote:** `com.northfield.bayscope`

## 1. Design Offline e Armazenamento Local de Dados
O BayScope opera offline por padrão. A decodificação de códigos de falha SAE J2012, os cálculos de plausibilidade de quadros congelados e o atlas visual de desgaste do motor são executados inteiramente no seu dispositivo, sem transmitir entradas de diagnóstico para nenhum servidor. Perfis de veículos, sessões de diagnóstico e inspeções visuais do motor são armazenados localmente no seu dispositivo usando Android Room e Jetpack DataStore.

## 2. Triagem Opcional de Motor por IA (Nível Pro)
Quando você escolhe explicitamente capturar ou selecionar uma imagem do compartimento do motor e toca em **Executar Triagem com IA**, a foto selecionada, o código OBD-II inserido, o resumo do quadro congelado e notas de observação opcionais são enviados por TLS para o Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para gerar recomendações de inspeção de diagnóstico. As permissões de câmera e galeria são solicitadas apenas quando você toca em Câmera ou Galeria, e as imagens nunca são vendidas ou usadas pelo BayScope para publicidade.

## 3. Sincronização Opcional de Oficina Multidispositivo (Nivel Pro)
Entrar com o Google (via Android Credential Manager) e habilitar a Sincronização em Nuvem do Firestore é estritamente opcional. Se você optar por entrar no locatário `bay-scope-22qfd` e acionar a Sincronização em Nuvem, seu endereço de e-mail, UID de usuário, perfis de veículos e sessões de diagnóstico salvas serão armazenados em um banco de dados Cloud Firestore isolado por locatário (`bay-scope`) sob o caminho da sua conta autenticada, para que você possa acessar o registro da sua oficina em vários dispositivos. Você pode sair a qualquer momento e continuar usando o BayScope offline.

## 4. Google Play Billing e Assinaturas
Assinaturas Pro e atualizações vitalícias (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) são processadas exclusivamente pelo Google Play Billing. A Northfield Software LTD nunca coleta ou armazena os dados do seu cartão de pagamento ou conta bancária.

## 5. Exportações, Backups e Exclusão de Dados
Notas de oficina em texto simples, registros CSV, relatórios PDF para mecânicos e backups JSON são criados no dispositivo apenas quando você inicia uma exportação. Você pode excluir sessões salvas, inspeções ou dados locais do aplicativo a qualquer momento dentro do app ou através das configurações do sistema Android, ou solicitar a exclusão de registros sincronizados na nuvem enviando um e-mail para maanindersinghsidhu@gmail.com.

## 6. Privacidade Infantil e Atualizações da Política
O BayScope é uma ferramenta de oficina automotiva não direcionada a menores de 13 anos. Atualizações desta política são publicadas em `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`.

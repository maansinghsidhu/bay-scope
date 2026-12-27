# BayScope (`bay-scope`)

Decodifique falhas OBD-II e inspecione velas, correias e vazamentos de motor lado a lado.

## Visão Geral
O BayScope é um painel de comandos de diagnóstico automotivo avançado que funciona offline, projetado para mecânicos amadores e profissionais de oficina. Ele combina um robusto decodificador offline de códigos de falha P/B/C/U SAE J2012 com cálculos de plausibilidade de quadros congelados (freeze-frame) e um atlas interativo de desgaste do compartimento do motor.

## Principais Recursos
- **Decodificador SAE J2012 Offline**: Consulta instantânea de códigos de falha P/B/C/U com pontuação de gravidade e ranqueamento de probabilidade de causa raiz, sem exigir conexão ativa com a internet.
- **Calculadora de Plausibilidade de Freeze-Frame**: Avalia ajustes de combustível STFT/LTFT, inclinação de aquecimento do arrefecimento e tensões de carga para detectar vazamentos de vácuo ocultos ou termostatos defeituosos.
- **Atlas Interativo do Motor**: Guia visual comparativo para depósitos em isolantes de velas, rachaduras em correias serpentinas e identificação de vazamentos de fluidos coloridos.
- **Registro de Sessões e Diagnóstico**: Grave sessões de diagnóstico e exporte notas de oficina limpas em texto simples ou CSV.
- **Triagem Profissional Gemini 2.5 Flash (Nível Pro)**: Análise multimodal de fotos do compartimento do motor com IA, correlacionando códigos de falha com a condição de velas e fluidos.
- **Sincronização de Oficina Multidispositivo**: Backup seguro da frota de veículos via Firebase Auth (Google Sign-In) e Cloud Firestore.
- **Relatórios Profissionais para Mecânicos**: Gere relatórios em PDF completos combinando telemetria OBD ao vivo com fotos anotadas de inspeção do motor.

## Arquitetura e Pilha Tecnológica
- **Interface**: Jetpack Compose, Material 3, tipografia Barlow Condensed e JetBrains Mono, suporte a tela cheia (edge-to-edge).
- **Arquitetura**: MVVM limpo, Kotlin Coroutines & Flow, banco de dados local Room, preferências DataStore.
- **Variantes Duplas**: `foss` (100% código aberto, zero rastreadores/binários proprietários) e `play` (Google Play Billing v8, Firebase Auth, Gemini AI).

## Política de Privacidade
[Política de Privacidade do BayScope](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## Instruções de Compilação
```bash
# Compilar APK de depuração FOSS
./gradlew :app:assembleFossDebug

# Executar testes unitários e instrumentados
./gradlew :app:testFossDebugUnitTest
```

## Licença
Apache-2.0 © 2026 Northfield Software LTD.

# INVESTOR PRO — versão inicial 0.1.0

Aplicativo Android nativo em Kotlin + Jetpack Compose + Room.

## O que já funciona
- Dashboard com patrimônio, custo investido e resultado estimado.
- Cadastro local de ações, FIIs, ETFs, BDRs, renda fixa, Tesouro e cripto.
- Cálculo de valor investido, valor de mercado e resultado com base nos valores informados.
- Cadastro e histórico de proventos.
- Exclusão de ativos.
- Dados persistidos localmente no aparelho (Room/SQLite).

## Limitações importantes desta versão
- Preços são informados manualmente; ainda não há cotação automática.
- Ainda não importa extratos B3/notas de corretagem.
- Ainda não calcula DARF nem substitui apuração fiscal.
- Não executa ordens nem se conecta à corretora.
- O cálculo do preço médio é um campo informado pelo usuário, não é recalculado a partir de operações nesta versão.

## Como abrir
1. Instale Android Studio (versão recente).
2. Abra a pasta `INVESTOR_PRO` no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Execute em um aparelho Android 8.0 ou superior ou emulador.

## Próximas etapas recomendadas
1. Livro de operações (compra/venda) com taxas e recálculo automático do preço médio.
2. Importação de arquivos da Área do Investidor/B3 e conciliação.
3. Cotação via provedor com plano gratuito, respeitando limites, atraso e termos de uso.
4. Motor fiscal com regras versionadas por ano-calendário e validação com Receita Federal.
5. Backup criptografado, exportação CSV/Excel/PDF e alertas.

## Gerar APK sem instalar Android Studio (compilação em nuvem)

O projeto inclui o workflow `.github/workflows/android-apk.yml`, que compila o APK de depuração no GitHub Actions.

1. Crie uma conta gratuita em https://github.com/ e entre nela.
2. Crie um repositório novo chamado `investor-pro` (pode ser privado).
3. Envie os arquivos e pastas deste projeto para o repositório, mantendo a estrutura. No GitHub, use **Add file → Upload files** pelo navegador.
4. Abra a aba **Actions** do repositório. Se solicitado, habilite os workflows.
5. A compilação começa após o envio dos arquivos. Também pode iniciar manualmente em **Actions → Build Android APK → Run workflow**.
6. Quando terminar com sucesso, abra a execução e baixe o artefato `investor-pro-debug-apk`. Dentro dele estará `app-debug.apk`.
7. No Android, abra o APK baixado e permita a instalação pelo navegador/gerenciador de arquivos quando o sistema solicitar.

O APK de depuração é destinado a testes. Para publicar na Play Store ou distribuir amplamente, será necessário criar uma versão de release assinada, guardar a chave de assinatura com segurança e testar o aplicativo em aparelhos reais.

**Privacidade:** o workflow compila o código-fonte. Não coloque senhas, tokens, dados de corretora ou credenciais pessoais no repositório.

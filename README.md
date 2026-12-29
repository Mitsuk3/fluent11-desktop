# Fluent 11 Desktop

Launcher Android em paisagem. A tela abre deitada, como um computador: ícones na área de trabalho, barra embaixo, menu iniciar, janelas do Explorador e das Configurações.

Não é um produto Microsoft. O nome e o desenho são originais.

## Instalar

1. Desinstale a versão antiga, se ela abria em pé ou fechava sozinha.
2. Instale `fluent11-desktop.apk`.
3. Gire o celular para a horizontal. O app trava nessa orientação.
4. Abra **Fluent 11** na gaveta, ou defina como tela inicial em Configurações, Sistema, Lançador padrão.

Android 8 ou mais novo.

## Gerar de novo

```bash
gradle -p android-launcher assembleDebug
```

O APK de teste sai em `android-launcher/app/build/outputs/apk/debug/`.

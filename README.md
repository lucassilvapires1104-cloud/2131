# VexBot Optimizer — Fabric 1.21.11

Projeto Fabric server-side para Java 21.

## O que esta versão faz
- Mede a duração média dos ticks em janelas configuráveis.
- Estima TPS a partir do tempo médio de tick.
- Registra a quantidade de jogadores conectados.
- Emite aviso quando a média de tick ultrapassa o limite configurado.
- Cria `config/vexbotoptimizer/config.properties` no primeiro início.

## Limitações importantes
Esta é uma primeira versão de diagnóstico. Ela **não altera o código interno do VexBot**, não controla a criação de bots e não garante 2.000 bots sem lag. Para integrar um controlador de lotes diretamente ao VexBot, é necessário conhecer a API/versão exata do VexBot e ter uma interface de integração suportada.

## Compilar
Requer JDK 21 e Gradle 9.2.0:
```bash
gradle clean build
```

O JAR remapeado fica em `build/libs/` e é publicado automaticamente pelo GitHub Actions como Artifact.

## GitHub Actions
O workflow está em `.github/workflows/main.yml`. Faça upload de toda a pasta do projeto para a raiz do repositório. Não coloque o projeto dentro de uma subpasta adicional.

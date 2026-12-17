# Sistema de Gestão de Biblioteca Universitária (TP2)

Programa standalone em Java 21, modelado em UML (Draw.io) e implementado com herança, polimorfismo, coleções e tratamento de exceções.

## Como executar

No Eclipse: importe este diretório como projeto existente e execute `biblioteca.App`.

No terminal (PowerShell), a partir da raiz do projeto:

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
$fontes = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d bin $fontes
java -cp bin biblioteca.App
```

Opção **1** no menu roda a demonstração dos casos de uso CU03, CU04 e CU05 (incluindo recusas por regra de negócio).

## Diagramas UML (Draw.io)

Arquivo único com uma aba por diagrama:

`docs/uml/diagramas-biblioteca.drawio`

Para regenerar o arquivo a partir do script (opcional): `python tools/gerar_drawio.py`

Abrir em [diagrams.net](https://app.diagrams.net/) (Arquivo → Abrir) ou na extensão Draw.io do VS Code / Cursor.

Abas:

1. Diagrama de classes
2. Sequência — empréstimo (CU03)
3. Sequência — devolução (CU04)
4. Sequência — reserva (CU05)
5. Comunicação — empréstimo (CU03)
6. Comunicação — devolução (CU04)
7. Comunicação — reserva (CU05)

Para o PDF do Moodle: em diagrams.net, **Arquivo → Exportar como → PNG** (uma aba de cada vez, fundo branco).

## Documentação

- `docs/REQUISITOS.md`
- `docs/CASOS_DE_USO.md`
- `docs/RASTREABILIDADE.md`

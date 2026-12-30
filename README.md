# antlr4emf

`antlr4emf` turns an ANTLR 4 grammar into an EMF metamodel and a parser that
returns EMF models. The goal: apply one Gradle plugin to a module with a `.g4`
grammar and get an `.ecore` metamodel, its EMF classes and a parser that fills
them. The grammar is the only required input and stays unedited; Eclipse is not
needed.

## Status

Work has started again after the 2017 proposal. No generator code exists yet.

The 2017 proposal, the ANTLR 4.5.4 snapshot and the original scripts are kept
on the `legacy` branch.

## Layout

- `testing/`: the test grammars from 2017. They become test cases for the
  generator; `testing/corner-cases/` describes the wanted metamodels.

## Licence

MIT, see `LICENSE`. `testing/complex-example/C.g4` keeps its own BSD licence,
see `THIRD-PARTY-NOTICES.md`.

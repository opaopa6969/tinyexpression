//! The `tinyexpression` command-line tool. Every command prints one line of JSON on stdout
//! (the contract in `tinyexpression_rs::api`, shared with the C ABI and wasm32) and exits
//! with the code listed in `--help`.

use std::env;
use std::fs;
use std::io::{self, Read};
use std::process::ExitCode;

use tinyexpression_rs::api::{self, Response, EXIT_IO, EXIT_USAGE};
use tinyexpression_rs::formula_info::{ExecutionBackend, LoaderOptions};
use tinyexpression_rs::P4Engine;

fn usage() -> &'static str {
    "usage: tinyexpression <parse|check|eval> [--p4-engine NAME] [FILE|-]\n       tinyexpression <parse|check> --types TABLE [FILE|-]\n       tinyexpression eval --trace [FILE|-]\n       tinyexpression <load|run> [--default-backend NAME] [--types TABLE] [FILE|-]\n       tinyexpression eval-context [--trace] [FILE|-]\n       tinyexpression run-context [FILE|-]"
}

fn help() -> String {
    format!(
        "tinyexpression {version} (ubnfc {ubnfc}) - TinyExpression without a JVM

{usage}
       tinyexpression --help | --version

Commands (input is FILE, or stdin when FILE is `-` or omitted):
  parse   parse a formula and print its typed AST        {{\"ok\":true,\"ast\":...}}
  check   parse, map and type-check a formula            {{\"ok\":true}}
                                                         (+ \"notes\" where a type was assumed)
  eval    evaluate a formula with the context-free evaluator
                                                         {{\"ok\":true,\"value\":...}}
  load    load a FormulaInfo document                    {{\"ok\":true,\"formulas\":[{{\"info\":...}}]}}
  run     load a FormulaInfo document and evaluate every formula once on an empty context
                                                         {{\"ok\":...,\"formulas\":[{{\"info\":...,\"value\"|\"error\":...}}]}}
  eval-context  evaluate the request's \"formula\" with its resultType, numberType,
          CalculationContext variables and stubbed externals (a JSON request, see README)
                                                         {{\"ok\":true,\"value\":...,\"text\":...}}
  run-context   run the request's FormulaInfo \"document\" on the request's context
  eval --trace, eval-context --trace
          evaluate with the Java-compatible tree walker and add its evaluation trace
          (every step: node kind, source span, value or error)
                                                         {{...,\"trace\":{{\"steps\":...,\"root\":...}}}}

Options:
  --p4-engine NAME         parse/check/eval: how the formula is read, type-neutral (default)
                           or ubnfc (the typed grammar, the previous default)
  --types TABLE            parse/check, load/run: a JSON file with the user's types, variables and
                           functions (docs/type-tables.md)
  --default-backend NAME   load/run: the backend for formulas without an explicit one
  --trace                  eval/eval-context: include the evaluation trace
  --help                   print this help
  --version                print the version and the ubnfc commit of the vendored parsers

Failures are printed as {{\"ok\":false,\"stage\":...}} on stdout (usage errors on stderr).

Exit codes:
  0  success
  2  invalid arguments
  3  parse failure (including trailing input and FormulaInfo syntax errors)
  4  mapping or type failure
  5  evaluation failure (run: at least one formula failed)
  6  I/O failure
  7  FormulaInfo load failure that is not a syntax error",
        version = api::VERSION,
        ubnfc = api::UBNFC_COMMIT,
        usage = usage(),
    )
}

fn source(argument: Option<&str>) -> Result<String, Response> {
    let result = match argument {
        Some(path) if path != "-" => fs::read_to_string(path),
        _ => {
            let mut source = String::new();
            io::stdin().read_to_string(&mut source).map(|_| source)
        }
    };
    result.map_err(|error| Response::error(EXIT_IO, "io", &error.to_string()))
}

fn time_seed() -> u64 {
    std::time::SystemTime::now()
        .duration_since(std::time::UNIX_EPOCH)
        .map(|d| d.as_nanos() as u64)
        .unwrap_or(0x9e37_79b9_7f4a_7c15)
}

fn usage_error() -> Result<Response, u8> {
    eprintln!("{}", usage());
    Err(EXIT_USAGE)
}

fn run(arguments: &[String]) -> Result<Response, u8> {
    let command = arguments.first().map(String::as_str);
    match command {
        Some("--help" | "-h" | "help") if arguments.len() == 1 => {
            println!("{}", help());
            Ok(Response {
                exit_code: 0,
                json: String::new(),
            })
        }
        Some("--version" | "-V") if arguments.len() == 1 => {
            println!(
                "tinyexpression {} (ubnfc {})",
                api::VERSION,
                api::UBNFC_COMMIT
            );
            Ok(Response {
                exit_code: 0,
                json: String::new(),
            })
        }
        Some("load" | "run") => {
            let mut options = LoaderOptions::java_tests();
            let mut path = None;
            let mut rest = arguments[1..].iter();
            while let Some(argument) = rest.next() {
                if argument == "--default-backend" {
                    let Some(backend) = rest.next().and_then(|name| ExecutionBackend::parse(name))
                    else {
                        return usage_error();
                    };
                    options.default_backend = backend;
                } else if argument == "--types" {
                    let Some(file) = rest.next() else {
                        return usage_error();
                    };
                    match source(Some(file)).and_then(|text| api::read_types(&text)) {
                        Ok(types) => options.type_table = Some(types),
                        Err(response) => return Ok(response),
                    }
                } else if path.is_none() {
                    path = Some(argument.as_str());
                } else {
                    return usage_error();
                }
            }
            Ok(match source(path) {
                Ok(input) => {
                    api::formula_info_json(&input, &options, command == Some("run"), time_seed())
                }
                Err(response) => response,
            })
        }
        Some("eval" | "eval-context")
            if arguments.get(1).map(String::as_str) == Some("--trace") && arguments.len() <= 3 =>
        {
            Ok(match source(arguments.get(2).map(String::as_str)) {
                Ok(input) if command == Some("eval") => api::eval_formula_trace_json(&input),
                Ok(input) => api::eval_trace_json(&input),
                Err(response) => response,
            })
        }
        Some("eval-context" | "run-context") if arguments.len() <= 2 => {
            Ok(match source(arguments.get(1).map(String::as_str)) {
                Ok(input) if command == Some("eval-context") => api::eval_context_json(&input),
                Ok(input) => api::formula_info_context_json(&input, &LoaderOptions::java_tests()),
                Err(response) => response,
            })
        }
        Some("parse" | "check")
            if arguments.get(1).map(String::as_str) == Some("--types")
                && (3..=4).contains(&arguments.len()) =>
        {
            let read = source(Some(&arguments[2]))
                .and_then(|types| Ok((types, source(arguments.get(3).map(String::as_str))?)));
            Ok(match read {
                Ok((types, input)) if command == Some("parse") => {
                    api::parse_json_with_types(&input, &types)
                }
                Ok((types, input)) => api::check_json_with_types(&input, &types),
                Err(response) => response,
            })
        }
        Some("parse" | "check" | "eval") => {
            let (engine, rest) = match &arguments[1..] {
                [flag, name, rest @ ..] if flag == "--p4-engine" => match P4Engine::parse(name) {
                    Some(engine) => (engine, rest),
                    None => return usage_error(),
                },
                rest => (P4Engine::default(), rest),
            };
            if rest.len() > 1 {
                return usage_error();
            }
            Ok(match source(rest.first().map(String::as_str)) {
                Ok(input) => match command {
                    Some("parse") => api::parse_json_with_engine(&input, engine),
                    Some("check") => api::check_json_with_engine(&input, engine),
                    _ => api::eval_json_with_engine(&input, engine),
                },
                Err(response) => response,
            })
        }
        _ => usage_error(),
    }
}

fn main() -> ExitCode {
    let arguments: Vec<String> = env::args().skip(1).collect();
    match run(&arguments) {
        Ok(response) => {
            if !response.json.is_empty() {
                println!("{}", response.json);
            }
            ExitCode::from(response.exit_code)
        }
        Err(code) => ExitCode::from(code),
    }
}

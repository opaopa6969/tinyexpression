//! What the Rust code that `tinyexpression-aot build-document` generates for a formula calls
//! (issue #263, stage 2; see [`super::codegen`]). The evaluation primitives of the closure
//! compiler and the tree walker, re-exported so the generated code computes exactly what they
//! compute. Not a stable API: the generated code is compiled against the runtime sources of the
//! same build.

pub use super::code_block::external_error as code_block_external_error;
pub use super::ops::*;
pub use super::{
    calculator_result, java_string, Context, ErrorKind, EvalError, ExternalCall, ExternalError,
    Host, NumberType, ResultType,
};
pub use crate::Value;
pub use std::collections::HashMap;

/// The evaluation state of generated code (`compile.rs`'s `Exec`).
pub struct Exec<'c, 'h, 'hh> {
    pub scope: Scope<'c>,
    pub host: &'h mut Host<'hh>,
    pub depth: usize,
}

impl<'c, 'h, 'hh> Exec<'c, 'h, 'hh> {
    pub fn new(context: &'c mut Context, host: &'h mut Host<'hh>) -> Self {
        Self {
            scope: Scope {
                base: context,
                frames: Vec::new(),
            },
            host,
            depth: 0,
        }
    }
}

/// `String.valueOf` with `null` as the empty string (`compile.rs`).
pub fn java_string_or_empty(value: &Value) -> String {
    if *value == Value::Null {
        String::new()
    } else {
        java_string(value)
    }
}

/// `Math.min(double, double)`.
pub fn math_min(a: f64, b: f64) -> f64 {
    super::java::math_min(a, b)
}

/// `Math.max(double, double)`.
pub fn math_max(a: f64, b: f64) -> f64 {
    super::java::math_max(a, b)
}

/// `Math.pow(double, double)`.
pub fn math_pow(base: f64, exponent: f64) -> f64 {
    super::java::math_pow(base, exponent)
}

/// `Double.parseDouble`, `None` where Java throws.
pub fn parse_double(input: &str) -> Option<f64> {
    super::java::parse_double(input)
}

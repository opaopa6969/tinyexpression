//! What the Rust that `tinyexpression-aot build --translate-java` generates from a Java code
//! block calls (issue #264; the translated range is `docs/java-to-rust-translation.md`). Each
//! function computes what the named Java library call computes; a Java exception becomes
//! [`ExternalError::Failed`] with the exception's name, which the evaluator reports as Java's
//! reflection reports a throwing method (`UnsupportedOperationException`). Not a stable API: the
//! translated code is compiled against the runtime sources of the same build.

pub use super::{java_string, ExternalError, HostObject, Variables};
pub use crate::Value;

/// `new <exception>(message)` thrown by the body, or raised by a library call; `class` is the
/// qualified name. The text is what the exception's `toString()` prints.
pub fn exception(class: &str, message: Option<String>) -> ExternalError {
    ExternalError::Failed(match message {
        Some(message) => format!("{class}: {message}"),
        None => class.to_owned(),
    })
}

/// A `NullPointerException`: a member of `null` was used.
pub fn null_pointer() -> ExternalError {
    exception("java.lang.NullPointerException", None)
}

/// A non-null reference, or a `NullPointerException`.
pub fn non_null<T>(value: &Option<T>) -> Result<&T, ExternalError> {
    value.as_ref().ok_or_else(null_pointer)
}

/// Integer `/` and `%` with Java's results: `ArithmeticException` for a zero divisor and the
/// two's complement wrap of `MIN / -1`.
pub trait JavaInteger: Copy {
    fn is_zero(self) -> bool;
    fn java_div(self, divisor: Self) -> Self;
    fn java_rem(self, divisor: Self) -> Self;
}
macro_rules! java_integer {
    ($($t:ty),*) => {$(
        impl JavaInteger for $t {
            fn is_zero(self) -> bool { self == 0 }
            fn java_div(self, divisor: Self) -> Self { self.wrapping_div(divisor) }
            fn java_rem(self, divisor: Self) -> Self { self.wrapping_rem(divisor) }
        }
    )*};
}
java_integer!(i32, i64);

pub fn div<T: JavaInteger>(dividend: T, divisor: T) -> Result<T, ExternalError> {
    if divisor.is_zero() {
        return Err(exception(
            "java.lang.ArithmeticException",
            Some("/ by zero".into()),
        ));
    }
    Ok(dividend.java_div(divisor))
}

pub fn rem<T: JavaInteger>(dividend: T, divisor: T) -> Result<T, ExternalError> {
    if divisor.is_zero() {
        return Err(exception(
            "java.lang.ArithmeticException",
            Some("/ by zero".into()),
        ));
    }
    Ok(dividend.java_rem(divisor))
}

// ---- string conversion (JLS 5.1.11), the operands of `+` with a String ----

pub fn string_of_float(value: f32) -> String {
    super::java::float_to_string(value)
}

pub fn string_of_double(value: f64) -> String {
    super::java::double_to_string(value)
}

/// A `char` (a UTF-16 unit). A lone surrogate has no Rust `char`; it becomes U+FFFD.
pub fn string_of_char(value: u16) -> String {
    char::from_u32(u32::from(value))
        .unwrap_or(char::REPLACEMENT_CHARACTER)
        .to_string()
}

pub fn string_of_string(value: &Option<String>) -> String {
    value.clone().unwrap_or_else(|| "null".into())
}

pub fn string_of_object(value: &Value) -> String {
    java_string(value)
}

/// `a + b` where either operand is a String, after both are converted.
pub fn concat(mut left: String, right: String) -> Option<String> {
    left.push_str(&right);
    Some(left)
}

/// A String as an `Object` (`null` stays `null`).
pub fn object_of_string(value: Option<String>) -> Value {
    value.map_or(Value::Null, Value::String)
}

// ---- java.lang.String ----

pub fn string_is_empty(value: &Option<String>) -> Result<bool, ExternalError> {
    Ok(non_null(value)?.is_empty())
}

/// `length()`: the number of UTF-16 units.
pub fn string_length(value: &Option<String>) -> Result<i32, ExternalError> {
    Ok(non_null(value)?.encode_utf16().count() as i32)
}

pub fn string_char_at(value: &Option<String>, index: i32) -> Result<u16, ExternalError> {
    let units: Vec<u16> = non_null(value)?.encode_utf16().collect();
    usize::try_from(index)
        .ok()
        .and_then(|i| units.get(i).copied())
        .ok_or_else(|| {
            exception(
                "java.lang.StringIndexOutOfBoundsException",
                Some(format!("index {index}, length {}", units.len())),
            )
        })
}

/// `equals(String)`: `false` for a `null` argument.
pub fn string_equals(
    value: &Option<String>,
    other: &Option<String>,
) -> Result<bool, ExternalError> {
    Ok(Some(non_null(value)?) == other.as_ref())
}

/// `toString()` of a String: the receiver itself.
pub fn string_to_string(value: &Option<String>) -> Result<Option<String>, ExternalError> {
    Ok(Some(non_null(value)?.clone()))
}

/// `chars()`: the UTF-16 units as `int`s, for `allMatch`, `anyMatch` and `noneMatch`.
pub fn string_chars(value: &Option<String>) -> Result<Vec<i32>, ExternalError> {
    Ok(non_null(value)?.encode_utf16().map(i32::from).collect())
}

pub fn all_match(
    units: Vec<i32>,
    mut predicate: impl FnMut(i32) -> Result<bool, ExternalError>,
) -> Result<bool, ExternalError> {
    for unit in units {
        if !predicate(unit)? {
            return Ok(false);
        }
    }
    Ok(true)
}

pub fn any_match(
    units: Vec<i32>,
    mut predicate: impl FnMut(i32) -> Result<bool, ExternalError>,
) -> Result<bool, ExternalError> {
    for unit in units {
        if predicate(unit)? {
            return Ok(true);
        }
    }
    Ok(false)
}

pub fn none_match(
    units: Vec<i32>,
    predicate: impl FnMut(i32) -> Result<bool, ExternalError>,
) -> Result<bool, ExternalError> {
    any_match(units, predicate).map(|any| !any)
}

// ---- java.util.Optional ----

/// `get()`: `NoSuchElementException` when empty.
pub fn optional_get<T>(value: Option<T>) -> Result<T, ExternalError> {
    value.ok_or_else(|| {
        exception(
            "java.util.NoSuchElementException",
            Some("No value present".into()),
        )
    })
}

// ---- CalculationContext ----

/// `getString(name)`. A `null` name finds nothing.
pub fn context_string(vars: &dyn Variables, name: &Option<String>) -> Option<String> {
    name.as_deref().and_then(|n| vars.string(n))
}

/// `getNumber(name)`: the number as the context holds it (`Float`, `Double`, `Integer`, ...).
pub fn context_number(vars: &dyn Variables, name: &Option<String>) -> Option<Value> {
    name.as_deref().and_then(|n| vars.number(n))
}

pub fn context_boolean(vars: &dyn Variables, name: &Option<String>) -> Option<bool> {
    name.as_deref().and_then(|n| vars.boolean(n))
}

// ---- java.lang.Number and java.lang.Object ----

fn number(value: &Value) -> Result<f64, ExternalError> {
    Ok(match value {
        Value::Null => return Err(null_pointer()),
        Value::Number(v) => f64::from(*v),
        Value::Double(v) => *v,
        Value::Int(v) => f64::from(*v),
        Value::Short(v) => f64::from(*v),
        Value::Byte(v) => f64::from(*v),
        // Exact for every long the narrower results need; see number_long.
        Value::Long(v) => *v as f64,
        _ => return Err(exception("java.lang.ClassCastException", None)),
    })
}

/// `floatValue()`.
pub fn number_float(value: &Value) -> Result<f32, ExternalError> {
    match value {
        Value::Number(v) => Ok(*v),
        Value::Long(v) => Ok(*v as f32),
        other => number(other).map(|v| v as f32),
    }
}

/// `doubleValue()`.
pub fn number_double(value: &Value) -> Result<f64, ExternalError> {
    number(value)
}

/// `longValue()`.
pub fn number_long(value: &Value) -> Result<i64, ExternalError> {
    match value {
        Value::Long(v) => Ok(*v),
        Value::Number(v) => Ok(*v as i64),
        other => number(other).map(|v| v as i64),
    }
}

/// `intValue()`: a `Long` narrows, a floating value saturates (`(int)` of it).
pub fn number_int(value: &Value) -> Result<i32, ExternalError> {
    match value {
        Value::Long(v) => Ok(*v as i32),
        Value::Number(v) => Ok(*v as i32),
        other => number(other).map(|v| v as i32),
    }
}

/// `shortValue()`: `(short) intValue()`, as `Number.shortValue` is.
pub fn number_short(value: &Value) -> Result<i16, ExternalError> {
    number_int(value).map(|v| v as i16)
}

/// `byteValue()`: `(byte) intValue()`, as `Number.byteValue` is.
pub fn number_byte(value: &Value) -> Result<i8, ExternalError> {
    number_int(value).map(|v| v as i8)
}

/// `toString()` of an `Object` or `Number`: `String.valueOf`, `NullPointerException` for null.
pub fn object_to_string(value: &Value) -> Result<Option<String>, ExternalError> {
    if *value == Value::Null {
        return Err(null_pointer());
    }
    Ok(Some(java_string(value)))
}

/// `new C()` of a helper class whose `toString()` returns `display`.
pub fn new_object(class_name: &str, display: &str) -> Value {
    Value::Object(HostObject::new(class_name, display))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn integer_division_follows_java() {
        assert_eq!(div(7, -2).unwrap(), -3);
        assert_eq!(rem(-7, 2).unwrap(), -1);
        assert_eq!(div(i32::MIN, -1).unwrap(), i32::MIN);
        assert_eq!(rem(i64::MIN, -1).unwrap(), 0);
        assert!(div(1, 0).is_err());
        assert!(rem(1i64, 0).is_err());
    }

    #[test]
    fn strings_count_utf16_units() {
        let s = Some("a😀".to_owned());
        assert_eq!(string_length(&s).unwrap(), 3);
        assert_eq!(string_char_at(&s, 1).unwrap(), 0xD83D);
        assert!(string_char_at(&s, 3).is_err());
        assert_eq!(string_chars(&s).unwrap(), vec![97, 0xD83D, 0xDE00]);
        assert!(string_is_empty(&None).is_err());
        assert!(!string_equals(&s, &None).unwrap());
        assert_eq!(string_of_string(&None), "null");
        assert_eq!(string_of_char(0xD83D), "\u{FFFD}");
    }

    #[test]
    fn numbers_narrow_as_java() {
        assert_eq!(number_int(&Value::Number(3.9e10)).unwrap(), i32::MAX);
        assert_eq!(number_int(&Value::Long((1 << 32) | 5)).unwrap(), 5);
        assert_eq!(number_byte(&Value::Int(300)).unwrap(), 44);
        assert_eq!(
            number_float(&Value::Long(9_007_199_254_740_993)).unwrap(),
            9_007_199_254_740_993i64 as f32
        );
        assert!(number_float(&Value::Null).is_err());
        assert!(object_to_string(&Value::Null).is_err());
    }
}

"""Bounded complex-number operations for the CALVORA companion API."""
import cmath
import math


def _number(value, name):
    if isinstance(value, bool):
        raise ValueError(f"{name} must be a finite number.")
    try:
        result = float(value)
    except (TypeError, ValueError, OverflowError) as exc:
        raise ValueError(f"{name} must be a finite number.") from exc
    if not math.isfinite(result):
        raise ValueError(f"{name} must be a finite number.")
    return result


def complex_operation(operation, a_real, a_imaginary, b_real=0, b_imaginary=0):
    a = complex(_number(a_real, "Real part A"), _number(a_imaginary, "Imaginary part A"))
    b = complex(_number(b_real, "Real part B"), _number(b_imaginary, "Imaginary part B"))
    if operation == "add":
        result = a + b
    elif operation == "subtract":
        result = a - b
    elif operation == "multiply":
        result = a * b
    elif operation == "divide":
        if b == 0:
            raise ValueError("Cannot divide by zero complex number.")
        result = a / b
    elif operation == "conjugate":
        result = a.conjugate()
    elif operation == "magnitude":
        magnitude = abs(a)
        if not math.isfinite(magnitude):
            raise ValueError("Magnitude exceeds the supported numeric range.")
        return {"real": 0.0, "imaginary": 0.0, "magnitude": magnitude, "argument_degrees": None, "scalar": magnitude}
    elif operation == "argument":
        return {"real": 0.0, "imaginary": 0.0, "magnitude": abs(a), "argument_degrees": math.degrees(cmath.phase(a)), "scalar": math.degrees(cmath.phase(a))}
    elif operation == "square_root":
        result = cmath.sqrt(a)
    else:
        raise ValueError("Unsupported complex-number operation.")
    if not math.isfinite(result.real) or not math.isfinite(result.imag):
        raise ValueError("Complex result exceeds the supported numeric range.")
    return {
        "real": result.real,
        "imaginary": result.imag,
        "magnitude": abs(result),
        "argument_degrees": math.degrees(cmath.phase(result)) if result else None,
    }

import sympy as sp
from .parser import parse_expression
from .validation import bounded_text


def _symbol(variable):
    if variable not in ("x", "y", "z"):
        raise ValueError("Choose x, y, or z as the variable.")
    return sp.Symbol(variable)


def _numeric_bound(value, name, angle_mode="DEG"):
    expression = parse_expression(bounded_text(str(value), name, 100), angle_mode=angle_mode)
    if expression.free_symbols or expression.is_real is False:
        raise ValueError(f"{name} must be a real numeric value.")
    numeric = sp.N(expression, 16)
    if numeric.is_finite is not True:
        raise ValueError(f"{name} must be finite.")
    return expression


def differentiate(expression, variable="x", at=None, angle_mode="DEG"):
    expression = bounded_text(expression, "Expression", 300)
    symbol = _symbol(variable)
    parsed = parse_expression(expression, angle_mode=angle_mode)
    if parsed.free_symbols - {symbol}:
        raise ValueError("Expression contains variables other than the selected variable.")
    result = sp.simplify(sp.diff(parsed, symbol))
    if result.has(sp.Derivative):
        raise ValueError("A symbolic derivative could not be resolved for this expression.")
    response = {"expression": str(parsed), "variable": variable, "exact": str(result), "evaluated_at": None, "approx": None}
    if at is not None:
        point = _numeric_bound(at, "Evaluation point", angle_mode)
        value = sp.N(result.subs(symbol, point), 16)
        if value.is_finite is not True:
            raise ValueError("Derivative is undefined at the selected point.")
        response["evaluated_at"] = str(point)
        response["approx"] = str(value)
    return response


def integrate(expression, variable="x", lower=None, upper=None, angle_mode="DEG"):
    expression = bounded_text(expression, "Expression", 300)
    symbol = _symbol(variable)
    parsed = parse_expression(expression, angle_mode=angle_mode)
    if parsed.free_symbols - {symbol}:
        raise ValueError("Expression contains variables other than the selected variable.")
    if (lower is None) != (upper is None):
        raise ValueError("Provide both integration limits, or leave both empty.")
    if lower is None:
        result = sp.integrate(parsed, symbol)
        if result.has(sp.Integral):
            raise ValueError("Symbolic antiderivative is not supported for this expression.")
        return {"expression": str(parsed), "variable": variable, "exact": str(result), "definite": False, "approx": None}
    lo = _numeric_bound(lower, "Lower limit", angle_mode)
    hi = _numeric_bound(upper, "Upper limit", angle_mode)
    result = sp.integrate(parsed, (symbol, lo, hi))
    if result.has(sp.Integral):
        try:
            numeric = sp.N(sp.Integral(parsed, (symbol, lo, hi)), 16)
        except Exception as exc:
            raise ValueError("This definite integral could not be evaluated.") from exc
        if numeric.is_finite is not True:
            raise ValueError("This definite integral could not be evaluated.")
        return {"expression": str(parsed), "variable": variable, "exact": "Numerical result only", "definite": True, "approx": str(numeric)}
    numeric = sp.N(result, 16)
    if numeric.is_finite is not True:
        raise ValueError("Integral is undefined for the selected limits.")
    return {"expression": str(parsed), "variable": variable, "exact": str(result), "definite": True, "approx": str(numeric)}

"""Bounded x/y value-table generation."""
import math
from .engine import calculate
from .parser import parse_expression


def generate_table(expression, start, end, step, angle_mode="DEG", max_rows=201):
    expression = str(expression).strip()
    if not expression or len(expression) > 300:
        raise ValueError("Enter a function of x (maximum 300 characters).")
    try:
        start, end, step = float(start), float(end), float(step)
    except (TypeError, ValueError, OverflowError) as exc:
        raise ValueError("Start, end, and step must be finite numbers.") from exc
    if not all(math.isfinite(v) for v in (start, end, step)):
        raise ValueError("Start, end, and step must be finite numbers.")
    if step == 0:
        raise ValueError("Step cannot be zero.")
    if (end - start) * step < 0:
        raise ValueError("Step must move from start toward end.")
    count = math.floor((end - start) / step + 1e-12) + 1
    if count < 1 or count > max_rows:
        raise ValueError(f"Table must contain between 1 and {max_rows} rows.")
    symbol = __import__("sympy").Symbol("x")
    parsed = parse_expression(expression, angle_mode=angle_mode)
    free = parsed.free_symbols
    if free - {symbol}:
        raise ValueError("Table function may use only variable x.")
    rows = []
    for index in range(count):
        x = start + index * step
        value = parsed.subs(symbol, x).evalf(15)
        if value.is_real is not True:
            raise ValueError(f"Function is not real at x={x:g}.")
        y = float(value)
        if not math.isfinite(y):
            raise ValueError(f"Function is undefined or outside range at x={x:g}.")
        rows.append({"x": x, "y": y})
    return rows

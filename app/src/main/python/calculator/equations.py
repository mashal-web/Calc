import sympy as sp
from .parser import parse_expression
from .validation import bounded_text

def solve_equation(equation, variable="x"):
    equation = bounded_text(equation, "Equation", 300).strip()
    if not equation or variable not in ("x", "y", "z"):
        raise ValueError("Enter an equation and choose x, y, or z.")
    if equation.count("=") > 1:
        raise ValueError("Use only one equals sign.")
    try:
        if "=" in equation:
            left, right = equation.split("=", 1)
            if not left.strip() or not right.strip():
                raise ValueError("Both sides of the equation are required.")
            expr = parse_expression(left) - parse_expression(right)
        else:
            expr = parse_expression(equation)
        symbol = sp.Symbol(variable)
        if expr.free_symbols - {symbol}:
            raise ValueError("Equation contains unsupported variables.")
        solutions = sp.solve(expr, symbol)
        if not solutions:
            if sp.simplify(expr) == 0:
                return ["All values satisfy the equation."]
            raise ValueError("No solution found.")
        return [str(sp.simplify(item)) for item in solutions]
    except ValueError:
        raise
    except Exception as exc:
        raise ValueError("Invalid equation. Use supported arithmetic and one variable.") from exc

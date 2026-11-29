import math
import re
import sympy as sp

_NUMBER = re.compile(r"^[+-]?(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?$")

def _matrix(data):
    if not isinstance(data, list) or not 1 <= len(data) <= 8:
        raise ValueError("Matrix must have 1–8 rows.")
    if any(not isinstance(row, list) or not 1 <= len(row) <= 8 for row in data):
        raise ValueError("Matrix must have 1–8 columns per row.")
    if len({len(row) for row in data}) != 1:
        raise ValueError("All matrix rows must have equal length.")
    converted = []
    for row in data:
        current = []
        for value in row:
            if isinstance(value, bool) or not isinstance(value, (int, float, str)):
                raise ValueError("Matrix entries must be finite numbers.")
            raw = str(value).strip()
            if not _NUMBER.fullmatch(raw):
                raise ValueError("Matrix entries must be finite numbers.")
            number = float(raw)
            if not math.isfinite(number):
                raise ValueError("Matrix entries must be finite numbers.")
            current.append(sp.Rational(raw))
        converted.append(current)
    return sp.Matrix(converted)

def matrix_operation(operation, a, b=None):
    A = _matrix(a)
    B = _matrix(b) if b is not None else None
    if operation in ("add", "subtract", "multiply") and B is None:
        raise ValueError("This operation requires matrix B.")
    if operation in ("add", "subtract") and A.shape != B.shape:
        raise ValueError("Addition and subtraction require equal matrix dimensions.")
    if operation == "multiply" and A.cols != B.rows:
        raise ValueError("Matrix multiplication requires columns of A to equal rows of B.")
    if operation in ("determinant", "inverse") and A.rows != A.cols:
        raise ValueError("This operation requires a square matrix.")
    try:
        operations = {
            "transpose": lambda: A.T,
            "determinant": lambda: A.det(),
            "inverse": lambda: A.inv(),
            "rank": lambda: sp.Matrix([[A.rank()]]),
            "add": lambda: A + B,
            "subtract": lambda: A - B,
            "multiply": lambda: A * B,
        }
        if operation not in operations:
            raise ValueError("Unsupported matrix operation.")
        result = operations[operation]()
    except (ValueError, sp.matrices.exceptions.NonInvertibleMatrixError):
        raise
    except Exception as exc:
        raise ValueError("Matrix operation could not be completed.") from exc
    if isinstance(result, sp.MatrixBase):
        return [[str(result[i, j]) for j in range(result.cols)] for i in range(result.rows)]
    return str(result)

import math

def _vector(values, name):
    if not isinstance(values, list) or not 1 <= len(values) <= 3:
        raise ValueError(f"{name} must contain 1–3 components.")
    result = []
    for value in values:
        if isinstance(value, bool):
            raise ValueError("Vector components must be finite numbers.")
        try:
            number = float(value)
        except (TypeError, ValueError, OverflowError) as exc:
            raise ValueError("Vector components must be finite numbers.") from exc
        if not math.isfinite(number):
            raise ValueError("Vector components must be finite numbers.")
        result.append(number)
    return result

def vector_operation(operation, a, b=None):
    A = _vector(a, "Vector A")
    B = _vector(b, "Vector B") if b is not None else None
    if operation == "magnitude":
        return math.hypot(*A)
    if operation == "unit":
        magnitude = math.hypot(*A)
        if magnitude == 0:
            raise ValueError("Zero vector has no unit vector.")
        return [x / magnitude for x in A]
    if B is None or len(A) != len(B):
        raise ValueError("Two vectors of equal dimension are required.")
    if operation == "add": return [x + y for x, y in zip(A, B)]
    if operation == "subtract": return [x - y for x, y in zip(A, B)]
    if operation == "dot": return sum(x * y for x, y in zip(A, B))
    if operation == "cross" and len(A) == len(B) == 3:
        return [A[1]*B[2]-A[2]*B[1], A[2]*B[0]-A[0]*B[2], A[0]*B[1]-A[1]*B[0]]
    if operation == "angle":
        denominator = math.hypot(*A) * math.hypot(*B)
        if denominator == 0:
            raise ValueError("Angle is undefined for a zero vector.")
        cosine = max(-1.0, min(1.0, sum(x*y for x, y in zip(A, B)) / denominator))
        return math.degrees(math.acos(cosine))
    raise ValueError("Unsupported vector operation.")

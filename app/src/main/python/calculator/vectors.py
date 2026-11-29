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
        result = math.hypot(*A)
        if not math.isfinite(result):
            raise ValueError("Vector magnitude exceeds the supported numeric range.")
        return result
    if operation == "unit":
        magnitude = math.hypot(*A)
        if not math.isfinite(magnitude):
            raise ValueError("Vector magnitude exceeds the supported numeric range.")
        if magnitude == 0:
            raise ValueError("Zero vector has no unit vector.")
        return [x / magnitude for x in A]
    if B is None or len(A) != len(B):
        raise ValueError("Two vectors of equal dimension are required.")
    if operation in ("add", "subtract"):
        result = [x + y if operation == "add" else x - y for x, y in zip(A, B)]
        if not all(math.isfinite(value) for value in result):
            raise ValueError("Vector result exceeds the supported numeric range.")
        return result
    if operation == "dot":
        result = sum(x * y for x, y in zip(A, B))
        if not math.isfinite(result):
            raise ValueError("Dot product exceeds the supported numeric range.")
        return result
    if operation == "cross" and len(A) == len(B) == 3:
        result = [A[1]*B[2]-A[2]*B[1], A[2]*B[0]-A[0]*B[2], A[0]*B[1]-A[1]*B[0]]
        if not all(math.isfinite(value) for value in result):
            raise ValueError("Cross product exceeds the supported numeric range.")
        return result
    if operation == "angle":
        magnitude_a = math.hypot(*A)
        magnitude_b = math.hypot(*B)
        if not math.isfinite(magnitude_a) or not math.isfinite(magnitude_b):
            raise ValueError("Vector magnitude exceeds the supported numeric range.")
        if magnitude_a == 0 or magnitude_b == 0:
            raise ValueError("Angle is undefined for a zero vector.")
        cosine = sum((x / magnitude_a) * (y / magnitude_b) for x, y in zip(A, B))
        return math.degrees(math.acos(max(-1.0, min(1.0, cosine))))
    raise ValueError("Unsupported vector operation.")

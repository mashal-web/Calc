def convert_base(value, from_base, to_base):
    if isinstance(from_base, bool) or isinstance(to_base, bool) or from_base not in (2, 8, 10, 16) or to_base not in (2, 8, 10, 16):
        raise ValueError("Bases supported: 2, 8, 10, 16.")
    raw = str(value).strip()
    if not raw or len(raw) > 256:
        raise ValueError("Enter a number up to 256 characters.")
    try:
        number = int(raw, int(from_base))
    except (ValueError, TypeError) as exc:
        raise ValueError("Number is invalid for the selected source base.") from exc
    sign = "-" if number < 0 else ""
    return sign + _digits(abs(number), int(to_base))

def _digits(number, base):
    chars = "0123456789ABCDEF"
    if number == 0:
        return "0"
    output = ""
    while number:
        number, remainder = divmod(number, base)
        output = chars[remainder] + output
    return output

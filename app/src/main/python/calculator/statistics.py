import math
from statistics import mean, median, variance, pstdev, stdev

def summarize(values):
    if not isinstance(values, list) or not 1 <= len(values) <= 10000:
        raise ValueError("Provide 1–10,000 data values.")
    data = []
    for value in values:
        if isinstance(value, bool):
            raise ValueError("All data values must be finite numbers.")
        try:
            number = float(value)
        except (TypeError, ValueError, OverflowError) as exc:
            raise ValueError("All data values must be finite numbers.") from exc
        if not math.isfinite(number):
            raise ValueError("All data values must be finite numbers.")
        data.append(number)
    average = mean(data)
    result = {
        "count": len(data), "mean": average, "median": median(data),
        "min": min(data), "max": max(data),
        "population_variance": sum((x - average) ** 2 for x in data) / len(data),
        "population_stddev": pstdev(data),
    }
    if len(data) >= 2:
        result["sample_variance"] = variance(data)
        result["sample_stddev"] = stdev(data)
    return result

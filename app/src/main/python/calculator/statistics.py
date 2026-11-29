import math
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

    scale = max(abs(value) for value in data)
    if scale == 0:
        average = population_std = population_variance = 0.0
    else:
        normalized = [value / scale for value in data]
        normalized_mean = math.fsum(normalized) / len(normalized)
        average = scale * normalized_mean
        normalized_variance = math.fsum((value - normalized_mean) ** 2 for value in normalized) / len(data)
        population_std = scale * math.sqrt(normalized_variance)
        population_variance = population_std * population_std

    if not all(math.isfinite(value) for value in (average, population_std, population_variance)):
        raise ValueError("Statistics exceed the supported numeric range.")

    sorted_data = sorted(data)
    frequencies = {}
    for value in data:
        frequencies[value] = frequencies.get(value, 0) + 1
    highest_frequency = max(frequencies.values())
    modes = sorted(value for value, count in frequencies.items() if count == highest_frequency) if highest_frequency > 1 else []
    middle = len(sorted_data) // 2
    median_value = sorted_data[middle] if len(sorted_data) % 2 else sorted_data[middle - 1] / 2.0 + sorted_data[middle] / 2.0

    result = {
        "count": len(data),
        "mean": average,
        "median": median_value,
        "mode": modes,
        "min": sorted_data[0],
        "max": sorted_data[-1],
        "population_variance": population_variance,
        "population_stddev": population_std,
    }
    if len(data) >= 2:
        sample_std = population_std * math.sqrt(len(data) / (len(data) - 1))
        sample_variance = sample_std * sample_std
        if not math.isfinite(sample_std) or not math.isfinite(sample_variance):
            raise ValueError("Sample statistics exceed the supported numeric range.")
        result["sample_variance"] = sample_variance
        result["sample_stddev"] = sample_std
    return result

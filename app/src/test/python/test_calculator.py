import math
import pytest

from calculator.engine import calculate
from calculator.calculus import differentiate, integrate
from calculator.equations import solve_equation
from calculator.matrices import matrix_operation
from calculator.conversions import convert_units
from calculator.statistics import summarize
from calculator.vectors import vector_operation
from calculator.number_systems import convert_base
from app import app


def test_calculator_arithmetic_and_angles():
    assert calculate("2+3*4")["result"]["approx"] == "14"
    assert calculate("sin(30)")["result"]["approx"] == "0.5"
    assert calculate("sin(pi/2)", angle_mode="RAD")["result"]["approx"] == "1"
    assert calculate("2×π")["result"]["exact"] == "2*pi"
    assert calculate("√(9)")["result"]["approx"] == "3"
    assert calculate("50%2")["result"]["approx"] == "1"


def test_equation_solver_uses_safe_expression_parser():
    assert solve_equation("x^2 - 5*x + 6 = 0") == ["2", "3"]
    with pytest.raises(ValueError):
        solve_equation("__import__('os').system('id')=0")


def test_matrix_operations_and_validation():
    assert matrix_operation("determinant", [[1, 2], [3, 4]]) == "-2"
    assert matrix_operation("multiply", [[1, 2]], [[3], [4]]) == [["11"]]
    with pytest.raises(ValueError):
        matrix_operation("add", [[1, 2]], [[1], [2]])
    with pytest.raises(ValueError):
        matrix_operation("transpose", [["__import__('os')"]])


def test_statistics_rejects_non_finite_and_boolean_values():
    result = summarize([2, 4, 4, 6])
    assert result["mean"] == 4
    assert result["population_variance"] == pytest.approx(2)
    with pytest.raises(ValueError):
        summarize([True, 2])
    with pytest.raises(ValueError):
        summarize([math.inf])
    with pytest.raises(ValueError):
        summarize([1e308, -1e308])


def test_conversions_and_absolute_zero():
    assert convert_units(100, "cm", "m") == 1
    assert convert_units(0, "C", "K") == pytest.approx(273.15)
    with pytest.raises(ValueError):
        convert_units(-274, "C", "K")
    with pytest.raises(ValueError):
        convert_units(-1, "K", "C")


def test_vectors_and_bases():
    assert vector_operation("dot", [1, 2, 3], [4, 5, 6]) == 32
    assert vector_operation("cross", [1, 0, 0], [0, 1, 0]) == [0, 0, 1]
    assert convert_base("FF", 16, 2) == "11111111"
    with pytest.raises(ValueError):
        vector_operation("magnitude", [True])


def test_flask_routes_and_template_resolve():
    client = app.test_client()
    assert client.get("/api/health").status_code == 200
    page = client.get("/")
    assert page.status_code == 200
    assert b"CALVORA" in page.data
    assert b"calculus-panel" in page.data
    response = client.post("/api/calculate", json={"expression": "2+2"})
    assert response.status_code == 200
    assert response.get_json()["result"]["approx"] == "4"
    derivative = client.post("/api/calculus/differentiate", json={"expression": "x^2", "at": 3})
    assert derivative.status_code == 200
    assert float(derivative.get_json()["result"]["approx"]) == pytest.approx(6)
    integral = client.post("/api/calculus/integrate", json={"expression": "x", "lower": 0, "upper": 2})
    assert integral.status_code == 200
    assert float(integral.get_json()["result"]["approx"]) == pytest.approx(2)
    equation = client.post("/api/equation", json={"equation": "x-3=0"})
    assert equation.get_json()["solutions"] == ["3"]

def test_symbolic_and_evaluated_calculus():
    derivative = differentiate("x^3", at=2)
    assert derivative["exact"] == "3*x**2"
    assert float(derivative["approx"]) == pytest.approx(12)
    integral = integrate("x^2", lower=0, upper=3)
    assert integral["exact"] == "9"
    assert float(integral["approx"]) == pytest.approx(9)
    antiderivative = integrate("sin(x)")
    assert antiderivative["exact"] == "-180*cos(pi*x/180)/pi"


def test_calculus_rejects_invalid_limits_and_variables():
    with pytest.raises(ValueError):
        integrate("x", lower=0)
    with pytest.raises(ValueError):
        differentiate("x+y", variable="x")

def test_parser_bounds_expensive_expressions():
    with pytest.raises(ValueError):
        calculate("2^1001")
    with pytest.raises(ValueError):
        calculate("171!")
    with pytest.raises(ValueError):
        calculate("factorial(2^100)")

def test_vector_large_values_remain_stable_or_fail_cleanly():
    assert vector_operation("angle", [1e308, 0], [1e308, 1e308]) == pytest.approx(45)
    with pytest.raises(ValueError):
        vector_operation("add", [1e308], [1e308])
    with pytest.raises(ValueError):
        vector_operation("unit", [1.7e308, 1.7e308])


@pytest.mark.parametrize("path", [
    "/api/calculate",
    "/api/calculus/differentiate",
    "/api/calculus/integrate",
    "/api/equation",
    "/api/matrix",
    "/api/convert",
    "/api/statistics",
    "/api/vector",
    "/api/table",
    "/api/complex",
    "/api/base",
])
def test_api_rejects_non_object_json_without_server_error(path):
    response = app.test_client().post(path, json=[1, 2, 3])
    assert response.status_code == 400
    assert response.get_json()["ok"] is False


def test_api_rejects_missing_or_invalid_calculation_payload():
    client = app.test_client()
    assert client.post("/api/calculate", json={}).status_code == 400
    assert client.post("/api/calculate", data="not json", content_type="application/json").status_code == 400


def test_symbolic_integration_respects_radian_mode():
    result = integrate("sin(x)", lower=0, upper="pi", angle_mode="RAD")
    assert result["exact"] == "2"
    assert float(result["approx"]) == pytest.approx(2)


def test_vector_table_and_complex_api_features():
    client = app.test_client()
    vector = client.post("/api/vector", json={"operation": "cross", "a": [1, 0, 0], "b": [0, 1, 0]})
    assert vector.status_code == 200
    assert vector.get_json()["result"] == [0, 0, 1]

    table = client.post("/api/table", json={"expression": "x^2", "start": -1, "end": 1, "step": 1})
    assert table.status_code == 200
    assert [row["y"] for row in table.get_json()["rows"]] == [1, 0, 1]

    complex_result = client.post("/api/complex", json={
        "operation": "multiply", "a_real": 1, "a_imaginary": 2,
        "b_real": 3, "b_imaginary": -1
    })
    assert complex_result.status_code == 200
    assert complex_result.get_json()["result"]["real"] == pytest.approx(5)
    assert complex_result.get_json()["result"]["imaginary"] == pytest.approx(5)
    magnitude = client.post("/api/complex", json={"operation": "magnitude", "a_real": 3, "a_imaginary": 4})
    assert magnitude.get_json()["result"]["scalar"] == pytest.approx(5)
    argument = client.post("/api/complex", json={"operation": "argument", "a_real": 0, "a_imaginary": 1})
    assert argument.get_json()["result"]["scalar"] == pytest.approx(90)


def test_new_mode_apis_reject_invalid_inputs():
    client = app.test_client()
    assert client.post("/api/table", json={"expression": "x", "start": 0, "end": 10, "step": 0}).status_code == 400
    assert client.post("/api/table", json={"expression": "__import__('os')", "start": 0, "end": 1, "step": 1}).status_code == 400
    assert client.post("/api/complex", json={"operation": "divide", "a_real": 1, "a_imaginary": 1, "b_real": 0, "b_imaginary": 0}).status_code == 400
    assert client.post("/api/complex", json={"operation": "add", "a_real": True, "a_imaginary": 0}).status_code == 400
    assert client.post("/api/vector", json={"operation": "cross", "a": [1, 2], "b": [3, 4]}).status_code == 400

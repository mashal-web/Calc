from flask import Flask, render_template, request, jsonify, send_from_directory
from calculator.engine import calculate
from calculator.calculus import differentiate, integrate
from calculator.equations import solve_equation
from calculator.matrices import matrix_operation
from calculator.conversions import convert_units
from calculator.statistics import summarize
from calculator.vectors import vector_operation
from calculator.number_systems import convert_base
from calculator.complex_numbers import complex_operation
from calculator.tables import generate_table

import os

ROOT = os.path.dirname(os.path.abspath(__file__))
app = Flask(__name__, template_folder=os.path.join(ROOT, "templates"), static_folder=os.path.join(ROOT, "static"))
app.config["MAX_CONTENT_LENGTH"] = 32 * 1024


def _json_payload():
    data = request.get_json(silent=True)
    if not isinstance(data, dict):
        raise ValueError("Send a JSON object.")
    return data


@app.errorhandler(413)
def request_too_large(_error):
    return jsonify({"ok": False, "error": "Request is too large (maximum 32 KB)."}), 413


@app.get("/")
def index():
    return render_template("index.html")


@app.get("/manifest.webmanifest")
def manifest():
    return send_from_directory(app.static_folder, "manifest.webmanifest", mimetype="application/manifest+json")


@app.get("/service-worker.js")
def service_worker():
    response = send_from_directory(app.static_folder, "service-worker.js", mimetype="application/javascript")
    response.headers["Service-Worker-Allowed"] = "/"
    response.headers["Cache-Control"] = "no-cache"
    return response


@app.get("/api/health")
def health():
    return jsonify({"ok": True, "name": "CALVORA"})


@app.post("/api/calculate")
def api_calculate():
    try:
        data = _json_payload()
        if not isinstance(data.get("expression"), str):
            raise ValueError("Send JSON with an expression string.")
        result = calculate(data["expression"], angle_mode=data.get("angle_mode", "DEG"), precision=data.get("precision", 10))
        return jsonify({"ok": True, **result})
    except (ValueError, ZeroDivisionError, TypeError) as exc:
        return jsonify({"ok": False, "error": str(exc) or "Invalid calculation."}), 400
    except Exception:
        app.logger.exception("Calculation failed")
        return jsonify({"ok": False, "error": "Calculation could not be completed."}), 400


@app.post("/api/calculus/differentiate")
def api_differentiate():
    try:
        data = _json_payload()
        result = differentiate(data.get("expression", ""), data.get("variable", "x"), data.get("at"), data.get("angle_mode", "DEG"))
        return jsonify({"ok": True, "result": result})
    except (ValueError, TypeError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/calculus/integrate")
def api_integrate():
    try:
        data = _json_payload()
        result = integrate(data.get("expression", ""), data.get("variable", "x"), data.get("lower"), data.get("upper"), data.get("angle_mode", "DEG"))
        return jsonify({"ok": True, "result": result})
    except (ValueError, TypeError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/equation")
def api_equation():
    try:
        data = _json_payload()
        solutions = solve_equation(data.get("equation", ""), data.get("variable", "x"))
        return jsonify({"ok": True, "solutions": solutions})
    except (ValueError, TypeError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/matrix")
def api_matrix():
    try:
        data = _json_payload()
        result = matrix_operation(data.get("operation"), data.get("a"), data.get("b"))
        return jsonify({"ok": True, "result": result})
    except (ValueError, TypeError, ZeroDivisionError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/convert")
def api_convert():
    try:
        data = _json_payload()
        value = convert_units(data.get("value"), data.get("from_unit"), data.get("to_unit"))
        return jsonify({"ok": True, "value": value})
    except (ValueError, TypeError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/statistics")
def api_statistics():
    try:
        data = _json_payload()
        return jsonify({"ok": True, "result": summarize(data.get("values", []))})
    except (ValueError, TypeError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/vector")
def api_vector():
    try:
        data = _json_payload()
        result = vector_operation(data.get("operation"), data.get("a"), data.get("b"))
        return jsonify({"ok": True, "result": result})
    except (ValueError, TypeError, ZeroDivisionError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/table")
def api_table():
    try:
        data = _json_payload()
        rows = generate_table(data.get("expression", ""), data.get("start"), data.get("end"), data.get("step"), data.get("angle_mode", "DEG"))
        return jsonify({"ok": True, "rows": rows})
    except (ValueError, TypeError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/complex")
def api_complex():
    try:
        data = _json_payload()
        result = complex_operation(data.get("operation"), data.get("a_real"), data.get("a_imaginary"), data.get("b_real", 0), data.get("b_imaginary", 0))
        return jsonify({"ok": True, "result": result})
    except (ValueError, TypeError, ZeroDivisionError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


@app.post("/api/base")
def api_base():
    try:
        data = _json_payload()
        result = convert_base(data.get("value"), data.get("from_base"), data.get("to_base"))
        return jsonify({"ok": True, "result": result})
    except (ValueError, TypeError) as exc:
        return jsonify({"ok": False, "error": str(exc)}), 400


def _serve():
    app.run(host="127.0.0.1", port=5000, debug=False, use_reloader=False, threaded=True)


def start_server():
    """Start the local calculator web server and wait until it responds."""
    import threading
    import time
    import urllib.request
    thread = threading.Thread(target=_serve, name="CALVORAFlaskServer", daemon=True)
    thread.start()
    url = "http://127.0.0.1:5000/api/health"
    deadline = time.time() + 20
    while time.time() < deadline:
        try:
            with urllib.request.urlopen(url, timeout=1) as response:
                if response.status == 200:
                    return True
        except Exception:
            time.sleep(0.25)
    raise RuntimeError("CALVORA local server failed to start")

import sys, io, traceback

def run(code):
    """Execute code, return everything printed (stdout + stderr + tracebacks)."""
    out = io.StringIO()
    old = sys.stdout, sys.stderr
    sys.stdout = sys.stderr = out
    try:
        exec(compile(code, "<editor>", "exec"), {"__name__": "__main__"})
    except BaseException:
        traceback.print_exc()
    finally:
        sys.stdout, sys.stderr = old
    return out.getvalue()

import subprocess
import sys
import time
import os
import signal

def run_command(command, description):
    print(f"Running: {description}...")
    try:
        subprocess.check_call(command, shell=True)
        print(f"PASS: {description}")
        return True
    except subprocess.CalledProcessError:
        print(f"FAIL: {description}")
        return False

def main():
    results = []

    # 1. Unit Tests (Backend)
    print("\n--- Backend Tests ---")
    results.append(run_command("./gradlew :encryptor-app:testDebugUnitTest", "Encryptor App Unit Tests"))

    # 2. Frontend Tests Setup
    print("\n--- Frontend Tests ---")
    try:
        # Generate HTML
        run_command("python3 extract_html.py", "Generate index.html")

        # Start Server
        print("Starting HTTP Server...")
        server_process = subprocess.Popen(["python3", "-m", "http.server", "8000"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        time.sleep(2) # Wait for server to start

        # Run Frontend Verifications
        if os.path.exists("verify_valid.py"):
            results.append(run_command("python3 verify_valid.py", "Verify Valid Input"))
        if os.path.exists("verify_spoof_validation.py"):
            results.append(run_command("python3 verify_spoof_validation.py", "Verify Spoof Validation"))

    except Exception as e:
        print(f"Frontend testing failed with exception: {e}")
        results.append(False)
    finally:
        # Cleanup Server
        if 'server_process' in locals():
            server_process.terminate()
            server_process.wait()

        # Cleanup HTML
        if os.path.exists("index.html"):
            os.remove("index.html")

    if all(results):
        print("\nAll tests passed successfully!")
        sys.exit(0)
    else:
        print("\nSome tests failed.")
        sys.exit(1)

if __name__ == "__main__":
    main()

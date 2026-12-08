"""Start the app with:  python -m bahin"""

import sys

from bahin.console_app import ConsoleApp


def main():
    try:
        sys.stdout.reconfigure(encoding="utf-8")  # so the peso sign prints correctly
    except (AttributeError, ValueError):
        pass
    ConsoleApp().run()


if __name__ == "__main__":
    main()

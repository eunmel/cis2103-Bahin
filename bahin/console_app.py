"""ConsoleApp: the text menu (a rough interface for Progress 1)."""

import datetime

from bahin.balance_calculator import BalanceCalculator
from bahin.demo_data import create_sunrise_boarding_house
from bahin.errors import ValidationError
from bahin.bill import Bill
from bahin.group import Group
from bahin.money import Money
from bahin.settlement_planner import SettlementPlanner
from bahin.split_rule import EqualSplitRule


class InputEnded(Exception):
    """Raised when the input stops (for example Ctrl+Z / Ctrl+D), so the app can exit cleanly."""


class ConsoleApp:
    """The text menu. It only talks to the user and calls the other classes;
    it holds no money rules itself.

    input_func and output_func default to Python's input() and print(). They are
    parameters only so the menu can be tested with fake input.
    """

    def __init__(self, input_func=input, output_func=print):
        self._input = input_func
        self._print = output_func
        self._calculator = BalanceCalculator()
        self._planner = SettlementPlanner()
        self._group = None

    def run(self):
        self._print("=== Bahin: shared expenses and chores (console prototype) ===")
        self._print("Payments and reminders are simulated. No real money moves.")
        try:
            self._group = self._choose_starting_group()
            actions = {
                "1": self._show_members,
                "2": self._add_member,
                "3": self._add_bill,
                "4": self._show_bills,
                "5": self._show_balances,
                "6": self._settle_up,
                "7": self._show_activity_log,
            }
            while True:
                self._show_menu()
                choice = self._read_line("Choose an option: ").strip()
                if choice == "0":
                    break
                action = actions.get(choice)
                if action is None:
                    self._print("Please choose a number from the menu.")
                    continue
                try:
                    action()
                except ValidationError as error:
                    self._print(f"Error: {error}")
        except (InputEnded, KeyboardInterrupt):
            self._print("")
        self._print("Goodbye!")

    # ---------- menu screens ----------

    def _choose_starting_group(self):
        while True:
            self._print("")
            self._print("1) Load demo data (Sunrise Boarding House)")
            self._print("2) Start a new empty group")
            choice = self._read_line("Choose 1 or 2: ").strip()
            if choice == "1":
                return create_sunrise_boarding_house()
            if choice == "2":
                while True:
                    try:
                        return Group(self._read_line("Group name: "))
                    except ValidationError as error:
                        self._print(f"Error: {error}")
            self._print("Please enter 1 or 2.")

    def _show_menu(self):
        self._print("")
        self._print(f"--- {self._group.name} ---")
        self._print("1) View members")
        self._print("2) Add member")
        self._print("3) Add shared bill")
        self._print("4) View bills")
        self._print("5) View balances")
        self._print("6) Settle up (simulated)")
        self._print("7) Activity log")
        self._print("0) Exit")

    def _show_members(self):
        if not self._group.members:
            self._print("No members yet. Choose 2 to add one.")
            return
        self._print_numbered_members()

    def _add_member(self):
        member = self._group.add_member(self._read_line("New member's name: "))
        self._print(f"Added {member.name}. They will only be part of bills added from now on.")

    def _add_bill(self):
        if not self._group.members:
            raise ValidationError("Add at least one member before adding a bill.")
        self._print("--- Add a shared bill ---")
        description = self._read_required("What is the bill for (e.g. VECO electricity)? ")
        category = self._read_required("Category (e.g. Electricity): ")
        amount = self._read_positive_money("Amount in pesos (e.g. 1299.00): ")
        bill_date = self._read_date()
        self._print_numbered_members()
        payer = self._choose_member("Who paid? (number): ")
        included = self._choose_included_members()

        bill = Bill(description, category, payer, amount, bill_date, included, EqualSplitRule())
        self._group.add_bill(bill)
        self._print(f"Bill saved. Shares ({bill.rule.name}):")
        self._print_shares(bill)

    def _show_bills(self):
        if not self._group.bills:
            self._print("No bills yet. Choose 3 to add one.")
            return
        total = Money.ZERO
        for bill in self._group.bills:
            self._print(f"{bill.date}  {bill.description} [{bill.category}] "
                        f"paid by {bill.payer}: {bill.amount}")
            self._print_shares(bill)
            total += bill.amount
        self._print(f"Total of all bills: {total}")

    def _show_balances(self):
        balances = self._calculator.calculate(self._group)
        check = Money.ZERO
        for member, balance in balances.items():
            if balance.is_positive():
                text = f"is owed {balance}"
            elif balance.is_negative():
                text = f"owes {-balance}"
            else:
                text = "is settled up"
            self._print(f"  {member} {text}")
            check += balance
        self._print(f"Sum of all balances: {check} (always zero)")

    def _settle_up(self):
        self._print("Method: match the biggest debtor with the biggest creditor until everyone is at zero.")
        self._print("This always settles everyone; it does not promise the fewest possible payments.")
        while True:
            suggestions = self._planner.suggest(self._calculator.calculate(self._group))
            if not suggestions:
                self._print("Everyone is settled up.")
                return
            self._print("Suggested payments (simulated):")
            for number, p in enumerate(suggestions, start=1):
                self._print(f"  {number}) {p.sender} pays {p.receiver} {p.amount} via {p.method}")
            choice = self._read_int("Mark which one as paid? (number, or 0 to go back): ",
                                    0, len(suggestions))
            if choice == 0:
                return
            self._group.record_payment(suggestions[choice - 1])
            self._print("Recorded as paid (simulated). No real money moved.")

    def _show_activity_log(self):
        lines = self._group.activity_log.describe_newest_first()
        if not lines:
            self._print("No activity yet.")
            return
        for line in lines:
            self._print(f"  {line}")

    # ---------- printing helpers ----------

    def _print_numbered_members(self):
        for number, member in enumerate(self._group.members, start=1):
            self._print(f"  {number}) {member}")

    def _print_shares(self, bill):
        for member, share in bill.calculate_shares().items():
            self._print(f"     {member}: {share}")

    # ---------- input helpers (each one repeats until the input is valid) ----------

    def _read_line(self, prompt):
        try:
            return self._input(prompt)
        except EOFError:
            raise InputEnded()

    def _read_required(self, prompt):
        while True:
            text = self._read_line(prompt).strip()
            if text:
                return text
            self._print("This cannot be blank.")

    def _read_int(self, prompt, minimum, maximum):
        while True:
            text = self._read_line(prompt).strip()
            try:
                value = int(text)
            except ValueError:
                value = None
            if value is not None and minimum <= value <= maximum:
                return value
            self._print(f"Please enter a whole number from {minimum} to {maximum}.")

    def _read_positive_money(self, prompt):
        while True:
            try:
                amount = Money.parse(self._read_line(prompt))
            except ValidationError as error:
                self._print(str(error))
                continue
            if amount.is_positive():
                return amount
            self._print("The amount must be greater than zero.")

    def _read_date(self):
        while True:
            text = self._read_line("Date (yyyy-mm-dd, blank = today): ").strip()
            if not text:
                return datetime.date.today()
            try:
                return datetime.date.fromisoformat(text)
            except ValueError:
                self._print("Please use the format yyyy-mm-dd, for example 2026-11-15.")

    def _choose_member(self, prompt):
        number = self._read_int(prompt, 1, len(self._group.members))
        return self._group.members[number - 1]

    def _choose_included_members(self):
        members = self._group.members
        while True:
            text = self._read_line("Split among (numbers separated by commas, or 'all'): ").strip()
            if text.lower() == "all":
                return list(members)
            chosen = []
            seen = set()
            valid = True
            for part in text.split(","):
                part = part.strip()
                if not part.isdecimal():
                    valid = False
                    break
                number = int(part)
                if number < 1 or number > len(members) or number in seen:
                    valid = False
                    break
                seen.add(number)
                chosen.append(members[number - 1])
            if valid:
                return chosen
            self._print("Enter valid member numbers, each at most once, like 1,2,4 - or 'all'.")

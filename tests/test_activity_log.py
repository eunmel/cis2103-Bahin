import datetime
import unittest

from bahin.activity_log import ActivityLog
from bahin.bill import Bill
from bahin.errors import ValidationError
from bahin.log_entry import BillLogEntry, LogEntry, PaymentLogEntry
from bahin.member import Member
from bahin.money import Money
from bahin.payment import Payment
from bahin.split_rule import EqualSplitRule


class ActivityLogTest(unittest.TestCase):

    def setUp(self):
        self.lijin = Member(1, "Lijin Rubyjane")
        self.miko = Member(2, "Miko Santos")

    def test_different_entry_types_describe_themselves_differently(self):
        bill = Bill("VECO electricity", "Electricity", self.lijin, Money.parse("3000"),
                    datetime.date(2026, 11, 3), [self.lijin, self.miko], EqualSplitRule())
        payment = Payment(self.miko, self.lijin, Money.parse("369.51"), "GCash", datetime.date(2026, 11, 20))

        entries = [
            BillLogEntry(datetime.datetime(2026, 11, 3, 9, 0), bill),
            PaymentLogEntry(datetime.datetime(2026, 11, 20, 18, 30), payment),
        ]
        for entry in entries:
            self.assertIsInstance(entry, LogEntry)  # both are LogEntry objects

        self.assertEqual("Lijin Rubyjane logged VECO electricity - \u20b13,000.00", entries[0].describe())
        self.assertTrue(entries[1].describe().startswith("Miko Santos paid Lijin Rubyjane \u20b1369.51 via GCash"))

    def test_newest_entry_comes_first(self):
        bill = Bill("Water", "Water", self.lijin, Money.parse("680"),
                    datetime.date(2026, 11, 3), [self.lijin, self.miko], EqualSplitRule())
        payment = Payment(self.miko, self.lijin, Money.parse("340"), "GCash", datetime.date(2026, 11, 4))
        log = ActivityLog()
        log.add(BillLogEntry(datetime.datetime(2026, 11, 3, 9, 0), bill))
        log.add(PaymentLogEntry(datetime.datetime(2026, 11, 4, 9, 0), payment))

        lines = log.describe_newest_first()
        self.assertEqual(2, len(lines))
        self.assertIn("Miko Santos paid", lines[0])
        self.assertIn("logged Water", lines[1])

    def test_only_log_entries_can_be_added(self):
        with self.assertRaises(ValidationError):
            ActivityLog().add(None)

    def test_log_entry_itself_cannot_be_created(self):
        with self.assertRaises(TypeError):
            LogEntry(datetime.datetime.now(), self.lijin)  # abstract class


if __name__ == "__main__":
    unittest.main()

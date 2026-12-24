"""Offline tests of evaluation bookkeeping. No model is trained on synthetic samples."""
import unittest
from evaluate_sms import metrics, split, template, template_metrics


class EvaluationTest(unittest.TestCase):
    def test_templates_cannot_cross_partitions(self):
        rows = [(word, i % 2) for i, word in enumerate([
            "Tin mẫu", "Hẹn họp", "Ngày mai", "Bưu kiện", "Giao hàng", "Lịch thi",
            "Đọc sách", "Tra cứu", "Chuyển 12345", "Chuyển 54321"])]
        train, valid = split(rows, [("Chuyển 11111", 1)])
        self.assertEqual(8, len(train) + len(valid))
        self.assertTrue({template(t) for t, _ in train}.isdisjoint(template(t) for t, _ in valid))

    def test_duplicate_templates_and_conflicting_labels(self):
        rows = [("Đơn số 22", 0), ("Đơn số 33", 1), ("Khuyến mãi", 1), ("Khuyến mãi", 1), ("Lịch họp", 0)]
        conflicts, score = template_metrics(rows, [0, 0, 1, 1, 0])
        self.assertEqual(conflicts, 1)
        self.assertEqual(score[:4], (1, 0, 1, 0))
        with self.assertRaises(ValueError):
            template_metrics(rows[:2], [1, 0])

    def test_confusion_order_and_empty_positive_class(self):
        rows = [("", 1), ("", 0), ("", 1), ("", 0)]
        self.assertEqual((1, 1, 1, 1), metrics(rows, [1, 1, 0, 0])[:4])
        self.assertEqual(0, metrics(rows, [0] * 4)[-1])


if __name__ == "__main__":
    unittest.main()

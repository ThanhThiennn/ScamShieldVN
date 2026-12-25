"""Offline tests of evaluation bookkeeping. No model is trained on synthetic samples."""
import unittest
from evaluate_sms import consistent_training, centroid, features, probability, metrics, split, template, template_metrics


class EvaluationTest(unittest.TestCase):
    def test_group_selection_does_not_overweight_repeated_train_rows(self):
        rows = [("Nộp phí 32", 1), ("Nộp phí 42", 1), ("Mời họp", 0), ("Ưu đãi", 0), ("Ưu đãi", 1)]
        grouped, count = consistent_training(rows)
        self.assertEqual((len(grouped), count), (2, 1))
        self.assertEqual(set(grouped), set(consistent_training(rows[::-1])[0]))
        with self.assertRaises(ValueError):
            consistent_training(rows[:2])

    def test_centroid_handles_vietnamese_vectors(self):
        weights = centroid([("Lịch học", 0), ("Nộp phí", 1)])
        self.assertLess(probability(weights, features("LỊCH HỌC")), .5)
        self.assertGreater(probability(weights, features("NỘP PHÍ")), .5)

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

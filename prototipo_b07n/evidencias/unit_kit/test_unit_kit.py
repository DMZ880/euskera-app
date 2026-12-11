"""Pruebas del kit de unidades. Ejecutar: python -I -X utf8 -m unittest discover -s prototipo_b07n/evidencias/unit_kit -p "test_*.py"
No forman parte de la CI (la suite JVM PersonalPlacesWriteTests prueba la unidad generada); sirven para tocar el kit con red."""
import dataclasses
import importlib.util
import shutil
import sys
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import unit_kit as K  # noqa: E402

_spec = importlib.util.spec_from_file_location('d06b_create_unit', HERE.parent / 'd06b' / 'create-unit.py')
d06b = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(d06b)
REPO = HERE.parents[2]


def swap(spec, key, **changes):
    return dataclasses.replace(spec, tasks=[dataclasses.replace(t, **changes) if t.key == key else t for t in spec.tasks])


class Variants(unittest.TestCase):
    def test_basque_only_drops_final_punctuation(self):
        self.assertEqual(K.eu_variants('Non dago udaletxea?'), ['Non dago udaletxea'])
        self.assertEqual(K.eu_variants('Kaixo'), [])

    def test_spanish_variants_keep_enye_and_cover_missing_accents(self):
        self.assertIn('Esta lejos', K.es_variants('¿Está lejos?'))
        self.assertTrue(all('ñ' in v for v in K.es_variants('¿Cómo año?')))
        self.assertNotIn('¿Está lejos?', K.es_variants('¿Está lejos?'))

    def test_choice_accepts_option_text_and_rejects_other_options(self):
        t = K.Task('c', 'choice', 'PRACTICE', 'x', 'p', 'A', 'b', ['S'], options={'A': 'Urrun dago?', 'B': 'Hurbil dago?'})
        sol, var, neg = K.answers_for(t)
        self.assertEqual(sol[0][0], ['A'])
        self.assertIn(['Urrun dago'], [p for p, _ in var])
        self.assertIn(['B'], [p for p, _ in neg]); self.assertIn(['Hurbil dago?'], [p for p, _ in neg])
        self.assertEqual(K.chance(t), 0.5)


class Guards(unittest.TestCase):
    def test_shipped_spec_is_valid(self):
        self.assertEqual(K.validate(d06b.SPEC), [])

    def test_invented_basque_is_refused(self):
        errors = K.validate(swap(d06b.SPEC, 'write-post', answer='Non dago ospitalea?'))
        self.assertTrue(any(e.startswith('EUSKERA_NO_LITERAL') for e in errors), errors)

    def test_invented_basque_in_a_gap_is_refused(self):
        errors = K.validate(swap(d06b.SPEC, 'gap-state', answer=['etxera', 'udaletxean']))
        self.assertTrue(any(e.startswith('EUSKERA_NO_LITERAL') for e in errors), errors)

    def test_too_many_letters_is_refused(self):
        choice = lambda k: K.Task(k, 'choice', 'PRACTICE', k, 'p', 'A', 'b', ['STREET'], options={'A': 'Urrun dago?', 'B': 'Hurbil dago?'})
        spec = dataclasses.replace(d06b.SPEC, tasks=[choice('c1'), choice('c2'), choice('c3')] + [t for t in d06b.SPEC.tasks if t.phase != 'PRACTICE'])
        self.assertTrue(any(e.startswith('TECLEADAS') for e in K.validate(spec)))

    def test_production_must_be_review(self):
        self.assertTrue(any('PRODUCTION exige' in e for e in K.validate(swap(d06b.SPEC, 'free-pair', kind='write', answer='Non dago udaletxea?'))))

    def test_negative_cannot_equal_an_accepted_answer(self):
        errors = K.validate(swap(d06b.SPEC, 'write-post', negatives=['Non dago posta bulego bat']))
        self.assertTrue(any('negativa coincide' in e for e in errors), errors)


class Build(unittest.TestCase):
    def test_build_is_deterministic_and_matches_the_shipped_unit(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / K.PRACTICE_RES / 'identity').mkdir(parents=True)
            shutil.copy(REPO / K.PRACTICE_RES / 'identity/manifest.json', root / K.PRACTICE_RES / 'identity/manifest.json')
            first = K.build(d06b.SPEC, root)
            self.assertEqual(first, K.build(d06b.SPEC, root))
            shipped = K.sha((REPO / K.PRACTICE_RES / d06b.SPEC.folder / 'manifest.json').read_bytes())
            self.assertEqual(first[0], shipped)


if __name__ == '__main__':
    unittest.main()

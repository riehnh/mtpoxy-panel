import importlib.util
from pathlib import Path
import unittest
from unittest.mock import patch

spec = importlib.util.spec_from_file_location('telegram_gateway', Path(__file__).resolve().parents[1]/'experimental/dhtnet/telegram_gateway.py')
gateway = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gateway)

class DhtTest(unittest.TestCase):
    def setUp(self):
        global dhtnet_control
        import dhtnet_control

    def test_gateway_only_accepts_telegram(self):
        for address in ['149.154.167.51', '91.108.4.1', '91.105.192.1']:
            self.assertTrue(gateway.permitted(address, 443))
        for address in ['127.0.0.1', '169.254.169.254', '10.0.0.1', '8.8.8.8', '::1']:
            self.assertFalse(gateway.permitted(address, 443))
        self.assertFalse(gateway.permitted('149.154.167.51', 22))

    def test_commands_not_interpreted_by_shell(self):
        with self.assertRaises(ValueError):
            dhtnet_control.control('start; reboot')

    def test_enrollment_rejects_stopped_node(self):
        with patch.object(dhtnet_control, 'status', return_value={'active': False}):
            with self.assertRaises(ValueError):
                dhtnet_control.enroll()

    def test_transport_uses_private_config_and_requires_running_node(self):
        import tempfile,json
        with tempfile.TemporaryDirectory() as folder, patch.object(dhtnet_control,'DIRECTORY',Path(folder)):
            (Path(folder)/'transport.json').write_text(json.dumps({'stun':'203.0.113.1:3479','turn':'203.0.113.1:3479','turn_user':'test','turn_password':'private-turn-key','turn_realm':'test','ignored':'do-not-return'}))
            with patch.object(dhtnet_control,'status',return_value={'active':False}):
                with self.assertRaises(ValueError):dhtnet_control.transport()
            with patch.object(dhtnet_control,'status',return_value={'active':True,'bootstrap':'203.0.113.1:40000'}):
                result=dhtnet_control.transport()
                self.assertEqual(result['turn_password'],'private-turn-key')
                self.assertNotIn('ignored',result)

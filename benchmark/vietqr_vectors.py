"""Independent offline oracle. All identifiers are artificial zero strings."""
from binascii import crc_hqx
from pathlib import Path

def tag(k, v):
    return f'{k}{len(v):02d}{v}'

def checksum(s):
    s += '6304'
    return s + f'{crc_hqx(s.encode(), 0xffff):04X}'

def payload(amount='', bin_id='000000', account='00000000', aid='A000000727',
            service='QRIBFTTA', currency='704', country='VN', more='', bank='', nested=''):
    receiver = tag('00',bin_id) + tag('01',account) + bank
    merchant = tag('00',aid) + tag('01',receiver) + tag('02',service) + nested
    return '0002010102' + ('12' if amount else '11') + tag('38',merchant) + tag('53',currency) + (
        tag('54',amount) if amount else '') + tag('58',country) + more

base = payload()
good = checksum(base)
rows = [('NONE',good), ('120000',checksum(payload('120000'))), ('700',checksum(payload('700.'))),
        ('50000',checksum(payload('50000', more=tag('62',tag('08','QA ONLY'))))),
        ('BadChecksum',good.replace('00000000','00000001',1)),
        ('BadChecksum',good[:-1] + ('1' if good[-1]=='0' else '0')),
        ('Invalid',good[:-2]), ('Invalid',good+'5802VN'), ('Invalid',good.lower())]
for text in [payload('0'),payload('-1'),payload('12.5'),payload('1'*14),payload('2 0'),payload(currency='840'),
             payload(country='US'),payload(bin_id='123'),payload(account='X'),payload(account='0'*20),
             payload(more='5802VN'),payload(nested='0001X'),payload(bank='0101X'),
             payload(more=tag('62','0801X0801Y')),payload(more=tag('62','0805X')),
             base.replace('000201','000202'),base.replace('5303704',''),base[:-6],
             base.replace('010211','010210'),base.replace('010211','010200'),
             base.replace('0010A','0099A'),base.replace('0010A','00+1A'),
             base.replace('000201010211','010211000201'),base.replace('010211','')]:
    rows.append(('Unsupported' if text == payload(currency='840') else 'Invalid',checksum(text)))
for text in [payload(aid='B000000727'),payload(service='QRIBFTTC'),payload(more=tag('62',tag('08','Thử'))),
             base.replace('3852','3752'),payload(more=tag('59','STORE'))]:
    rows.append(('Unsupported',checksum(text)))
assert len({s for _,s in rows}) == len(rows)
Path('app/src/test/resources/evaluation/vietqr.tsv').write_text(
    ''.join(f'{expected}\t{raw}\n' for expected,raw in rows), encoding='utf-8',newline='\n')
print(len(rows),'vectors')

INSERT INTO system_canned_message (
    japanese_text,
    vietnamese_text,
    indonesian_text,
    tagalog_text,
    group_type
) VALUES
-- あいさつ (Greetings)
('おはようございます', 'Chào buổi sáng',            'Selamat pagi',       'magandang umaga po',         'あいさつ'),
('こんにちは',         'Xin chào',                   'Selamat siang',      'Magandang hapon po',         'あいさつ'),
('こんばんは',         'Buổi tối vui vẻ',             'Selamat malam',      'Magandang gabi　po',         'あいさつ'),
('お疲れさまでした',   'Cảm ơn bạn đã làm việc chăm chỉ', 'Terima kasih atas kerja kerasmu', 'salamat sa iyong pagsusumikap.', 'あいさつ'),
('お願いします',       'Xin vui lòng',               'Silakan',            'pakiusap',                   'あいさつ'),
('ありがとうございます', 'Cảm ơn',                     'Terima kasih',       'Salamat',                    'あいさつ'),
('どういたしまして',   'Không có chi',               'Sama-sama',          'Walang anuman',              'あいさつ'),
('申し訳ありません',   'rất xin lỗi',                 'sangat menyesal',    'sobrang sorry',              'あいさつ'),
('帰ります',           'Tôi đang về nhà',             'aku akan pulang',    'uuwi na ako',                'あいさつ'),

-- 報告 (Reports)
('終わりました',         'nó đã kết thúc rồi',         'ini sudah berakhir', 'tapos na',                   '報告'),
('もう少しで終わります', 'Gần kết thúc rồi',           'Ini hampir berakhir','Malapit nang matapos',        '報告'),
('まだ終わっていません', 'nó vẫn chưa kết thúc',        'ini belum berakhir', 'hindi pa tapos',              '報告'),
('確認をお願いします',   'Vui lòng kiểm tra',           'Mohon konfirmasi',  'Mangyaring suriin',           '報告'),
('問題が発生しました',   'đã xảy ra sự cố',             'Masalah telah terjadi', 'May naganap na problema',  '報告'),
('上手くいきません',     'Tình hình không tốt.',        'Itu tidak berhasil', 'Hindi ito gumagana',          '報告'),
('解決しました',         'đã giải quyết',                'terselesaikan',      'naresolba',                   '報告'),
('大丈夫です',           'Không sao đâu',                'itu tidak masalah',  'ayos lang',                   '報告'),
('体調が悪いです',       'Tôi cảm thấy không khỏe',     'aku tidak merasa sehat', 'Hindi maganda ang pakiramdam ko', '報告'),
('少し遅れます',         'Tôi sẽ đến muộn một chút',    'Aku akan sedikit terlambat', 'Medyo male-late na ako',  '報告'),

-- 生活 (Daily Life)
('待ってください',         'Vui lòng chờ',                'Harap tunggu',       'Mangyaring maghintay',           '生活'),
('教えてください',         'Xin hãy dạy tôi',             'tolong ajari aku',   'paki turuan ako',                '生活'),
('分かりました',           'tôi hiểu rồi',                'saya mengerti',      'naiintindihan ko',               '生活'),
('助けてくれてありがとう', 'Cảm ơn sự hợp tác của bạn.',   'Terima kasih atas bantuannya', 'Salamat sa anumang tulong', '生活'),
('どうすればよいですか？', 'Tôi nên làm gì?',             'Apa yang harus saya lakukan?','Ano ang dapat kong gawin?',    '生活'),
('困っています',           'Tôi đang gặp rắc rối',        'aku dalam masalah',  'may problema ako',               '生活'),
('病院に行きたいです',     'Tôi muốn đi bệnh viện',       'Saya ingin pergi ke rumah sakit','Gusto kong pumunta sa ospital','生活'),
('買い物に行きたいです',   'Tôi muốn đi mua sắm',         'saya mau belanja',   'Gusto kong mag-shopping.',      '生活'),
('役所に行きたいです',     'Tôi muốn đến văn phòng chính phủ','Saya ingin pergi ke kantor pemerintah','Gusto kong pumunta sa opisina ng gobyerno.','生活'),
('理解できませんでした',   'Tôi không hiểu',              'Saya tidak mengerti','hindi ko naintindihan',         '生活');

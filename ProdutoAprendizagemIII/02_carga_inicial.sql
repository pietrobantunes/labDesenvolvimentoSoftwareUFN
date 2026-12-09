
USE museu_noticias;
INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES
('Administrador do Sistema', 'admin@museu.com',
 'pbkdf2$65536$0k5guTvFbSdfL85Z+JzQTA==$+brCHIIPy1Co04wolTpcLUqPBJ1pir4Vh9XMg95RMP0=',
 'ADMINISTRADOR', TRUE),
('Equipe de Comunicação', 'editor@museu.com',
 'pbkdf2$65536$imTm52t6eQ6lOUzQOl2LoQ==$hC8F/snNtrDow5//kaDAAB6Ad5YII3mCs+FhBf7rg5I=',
 'EDITOR', TRUE),
('Leitor de Teste', 'leitor@museu.com',
 'pbkdf2$65536$m1MW6XUNjMeFMzgjxpocbA==$lDvcORmknF9t+LiY4u7IEtNSk7wapQc2gEFHbAL5ViU=',
 'LEITOR', TRUE);
INSERT INTO categoria (nome, descricao) VALUES
('Exposições',  'Exposições temporárias e de longa duração do museu'),
('Eventos',     'Eventos, palestras, rodas de conversa e celebrações'),
('Acervo',      'Novas aquisições, restauros e curiosidades do acervo'),
('Comunidade',  'Ações com a comunidade negra santa-mariense'),
('Oficinas',    'Oficinas, cursos e atividades educativas'),
('Datas Comemorativas', 'Datas importantes para a cultura afro-brasileira');
INSERT INTO noticia
    (titulo, resumo, texto, imagem_capa, categoria_id, autor_id, situacao, destaque, data_criacao, data_publicacao)
VALUES
('Museu abre a programação do Novembro Negro',
 'Mês da Consciência Negra terá exposições, rodas de conversa e apresentações culturais ao longo de todo o mês.',
 'O Museu Treze de Maio apresenta a programação especial do Novembro Negro. Ao longo do mês, o público poderá participar de rodas de conversa, visitas mediadas, apresentações de grupos culturais e oficinas abertas à comunidade.\n\nToda a programação é gratuita. Escolas e grupos interessados em visitas agendadas devem entrar em contato com a equipe do museu.',
 NULL, 2, 2, 'PUBLICADA', TRUE, '2026-10-28 09:00:00', '2026-11-01 08:00:00'),

('Nova exposição celebra a memória dos clubes sociais negros',
 'Mostra reúne fotografias, documentos e objetos que contam a história dos clubes sociais negros do Rio Grande do Sul.',
 'A nova exposição temporária do museu reúne fotografias, atas, convites de bailes e objetos pessoais doados por famílias da comunidade. A curadoria destaca o papel dos clubes sociais negros como espaços de sociabilidade, resistência e afirmação da identidade.\n\nA exposição pode ser visitada de terça a sábado, no horário de funcionamento do museu.',
 NULL, 1, 2, 'PUBLICADA', TRUE, '2026-11-05 10:00:00', '2026-11-10 10:00:00'),

('Acervo recebe doação de fotografias históricas',
 'Conjunto de fotografias de famílias santa-marienses foi doado ao museu e passará por processo de catalogação.',
 'O museu recebeu a doação de um conjunto de fotografias que registram festas, casamentos e encontros de famílias negras de Santa Maria. As imagens passarão por higienização, digitalização e catalogação antes de serem disponibilizadas para pesquisa.\n\nPesquisadores interessados poderão solicitar acesso ao material digitalizado junto à equipe do acervo.',
 NULL, 3, 2, 'PUBLICADA', FALSE, '2026-11-12 14:00:00', '2026-11-14 09:30:00'),

('Oficina de turbantes está com inscrições abertas',
 'Atividade gratuita aborda a história, os significados e as técnicas de amarração de turbantes.',
 'A oficina será conduzida por uma convidada da comunidade e abordará a história e os significados dos turbantes na cultura afro-brasileira, além de técnicas práticas de amarração.\n\nAs vagas são limitadas. Inscrições presenciais na recepção do museu.',
 NULL, 5, 2, 'PUBLICADA', FALSE, '2026-11-15 11:00:00', '2026-11-17 08:00:00'),

('20 de Novembro: Dia Nacional de Zumbi e da Consciência Negra',
 'Museu terá programação especial durante todo o dia, com entrada franca.',
 'No Dia Nacional de Zumbi e da Consciência Negra, o museu abrirá as portas com programação especial: apresentações musicais, contação de histórias para crianças e visitas mediadas às exposições.\n\nA data é um convite à reflexão sobre a luta contra o racismo e à valorização da cultura afro-brasileira.',
 NULL, 6, 2, 'PUBLICADA', FALSE, '2026-11-16 09:00:00', '2026-11-19 18:00:00'),

('Roda de conversa reúne lideranças comunitárias',
 'Encontro debateu memória, território e o papel do museu junto à comunidade negra de Santa Maria.',
 'A roda de conversa reuniu lideranças de diferentes bairros da cidade para debater a preservação da memória negra local e as formas de participação da comunidade nas atividades do museu.\n\nAs contribuições do encontro serão utilizadas no planejamento das ações do próximo ano.',
 NULL, 4, 2, 'PUBLICADA', FALSE, '2026-11-22 15:00:00', '2026-11-24 10:00:00'),

('Programação de dezembro (rascunho)',
 'Rascunho com as atividades previstas para dezembro. Ainda não deve aparecer no feed.',
 'Texto em elaboração pela equipe de comunicação.',
 NULL, 2, 2, 'RASCUNHO', FALSE, '2026-12-01 09:00:00', NULL),

('Horário especial de férias de 2025',
 'Comunicado antigo sobre o horário de funcionamento nas férias. Arquivado, não deve aparecer no feed.',
 'O museu funcionou em horário reduzido durante o período de férias.',
 NULL, 4, 2, 'ARQUIVADA', FALSE, '2025-12-15 09:00:00', '2025-12-16 09:00:00');
INSERT INTO noticia_salva (usuario_id, noticia_id) VALUES (3, 2);

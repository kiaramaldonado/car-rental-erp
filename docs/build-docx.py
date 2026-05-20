#!/usr/bin/env python3
"""
Genera la documentación completa del proyecto CarFleet ERP en un único .docx
siguiendo la estructura exigida por el profesor:
  1. Memoria descriptiva
  2. Memoria justificativa / técnica / de cálculo
  3. Pliego de condiciones
  4. Presupuesto
  5. Planimetría
  + Anexo: Manual de usuario
"""
from docx import Document
from docx.shared import Pt, Cm, RGBColor, Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

doc = Document()

# ── Estilos base ──────────────────────────────────────────────────────────────
style = doc.styles['Normal']
style.font.name = 'Calibri'
style.font.size = Pt(11)

for s in doc.sections:
    s.top_margin = Cm(2.5)
    s.bottom_margin = Cm(2.5)
    s.left_margin = Cm(2.5)
    s.right_margin = Cm(2.5)

BLUE = RGBColor(0x09, 0x69, 0xDA)
DARK = RGBColor(0x1F, 0x23, 0x28)
GREY = RGBColor(0x57, 0x60, 0x6A)


def add_page_break():
    doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)


def h1(text):
    p = doc.add_heading(text, level=1)
    for r in p.runs:
        r.font.color.rgb = BLUE
        r.font.size = Pt(20)


def h2(text):
    p = doc.add_heading(text, level=2)
    for r in p.runs:
        r.font.color.rgb = DARK
        r.font.size = Pt(15)


def h3(text):
    p = doc.add_heading(text, level=3)
    for r in p.runs:
        r.font.color.rgb = DARK
        r.font.size = Pt(12)


def para(text, bold=False, italic=False, size=None, align=None, color=None):
    p = doc.add_paragraph()
    if align == 'center':
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    elif align == 'right':
        p.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    elif align == 'justify':
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    r = p.add_run(text)
    r.bold = bold
    r.italic = italic
    if size:
        r.font.size = Pt(size)
    if color:
        r.font.color.rgb = color
    return p


def bullet(items, style_name='List Bullet'):
    for it in items:
        p = doc.add_paragraph(it, style=style_name)


def numbered(items):
    for it in items:
        doc.add_paragraph(it, style='List Number')


def table(headers, rows, col_widths=None):
    t = doc.add_table(rows=1 + len(rows), cols=len(headers))
    t.style = 'Light Grid Accent 1'
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    # header
    for i, h in enumerate(headers):
        cell = t.rows[0].cells[i]
        cell.text = ''
        p = cell.paragraphs[0]
        r = p.add_run(h)
        r.bold = True
        r.font.size = Pt(10)
        r.font.color.rgb = RGBColor(0xFF, 0xFF, 0xFF)
        shade(cell, '0969DA')
    for ri, row in enumerate(rows, start=1):
        for ci, v in enumerate(row):
            cell = t.rows[ri].cells[ci]
            cell.text = ''
            p = cell.paragraphs[0]
            r = p.add_run(str(v))
            r.font.size = Pt(10)
    if col_widths:
        for i, w in enumerate(col_widths):
            for row in t.rows:
                row.cells[i].width = Cm(w)
    doc.add_paragraph()  # spacer


def shade(cell, hex_color):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:val'), 'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'), hex_color)
    tc_pr.append(shd)


def code_block(text):
    p = doc.add_paragraph()
    r = p.add_run(text)
    r.font.name = 'Menlo'
    r.font.size = Pt(9)
    rPr = r._element.get_or_add_rPr()
    rFonts = OxmlElement('w:rFonts')
    for k in ('w:ascii', 'w:hAnsi', 'w:cs'):
        rFonts.set(qn(k), 'Menlo')
    rPr.append(rFonts)
    p.paragraph_format.left_indent = Cm(0.5)


# ════════════════════════════════════════════════════════════════════════════
# PORTADA
# ════════════════════════════════════════════════════════════════════════════
for _ in range(8):
    doc.add_paragraph()

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run('CarFleet ERP')
r.bold = True
r.font.size = Pt(36)
r.font.color.rgb = BLUE

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run('Sistema de Gestión Integral para Empresa de Alquiler de Vehículos sin Conductor')
r.italic = True
r.font.size = Pt(14)
r.font.color.rgb = GREY

doc.add_paragraph()
doc.add_paragraph()

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run('Documentación Técnica del Proyecto')
r.font.size = Pt(16)
r.bold = True

doc.add_paragraph()
p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run('Memoria · Pliego de Condiciones · Presupuesto · Planimetría')
r.italic = True
r.font.size = Pt(12)
r.font.color.rgb = GREY

for _ in range(8):
    doc.add_paragraph()

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run('Autora: ').bold = True
p.add_run('Kiara Maldonado').font.size = Pt(12)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run('Centro: ').bold = True
p.add_run('Salesianos La Cuesta · Tenerife').font.size = Pt(12)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run('Fecha: ').bold = True
p.add_run('Mayo de 2026').font.size = Pt(12)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run('Versión: ').bold = True
p.add_run('1.0').font.size = Pt(12)

add_page_break()

# ════════════════════════════════════════════════════════════════════════════
# ÍNDICE
# ════════════════════════════════════════════════════════════════════════════
h1('Índice General')

indice = [
    ('1.  MEMORIA DESCRIPTIVA',                 '4'),
    ('     1.1 Datos generales del proyecto',   '4'),
    ('     1.2 ¿Quién lo ordena? Datos del cliente', '5'),
    ('     1.3 ¿Dónde se va a ejecutar?',       '5'),
    ('     1.4 ¿En qué consiste el encargo?',   '6'),
    ('          1.4.1 Valoración de la necesidad de una web', '6'),
    ('          1.4.2 Módulos a implementar',   '7'),
    ('          1.4.3 Multiplataforma y descargable', '9'),
    ('     1.5 ¿Quién lo va a realizar? Datos del desarrollador', '10'),
    ('     1.6 ¿Cómo se va a realizar el encargo?', '10'),
    ('2.  MEMORIA JUSTIFICATIVA / TÉCNICA',     '13'),
    ('     2.1 Justificación de la arquitectura', '13'),
    ('     2.2 Justificación del stack tecnológico', '14'),
    ('     2.3 Marco normativo aplicable',      '16'),
    ('          2.3.1 Protección de datos: LOPDGDD y RGPD', '16'),
    ('          2.3.2 Régimen Económico-Fiscal de Canarias: IGIC', '18'),
    ('          2.3.3 Otra normativa de aplicación', '18'),
    ('     2.4 Estándares técnicos aplicados',  '19'),
    ('3.  PLIEGO DE CONDICIONES',               '20'),
    ('     3.1 Condiciones generales',          '20'),
    ('     3.2 Condiciones técnicas',           '21'),
    ('     3.3 Condiciones económicas. Hitos de pago', '22'),
    ('     3.4 Condiciones legales y de propiedad intelectual', '23'),
    ('     3.5 Garantía y mantenimiento',       '24'),
    ('4.  PRESUPUESTO',                         '25'),
    ('     4.1 Bases del presupuesto',          '25'),
    ('     4.2 Capítulos y partidas',           '26'),
    ('     4.3 Hoja resumen — Presupuesto de Ejecución Material (P.E.M.)', '30'),
    ('     4.4 Gastos generales y beneficio industrial', '31'),
    ('     4.5 Presupuesto de Contrata e IGIC', '31'),
    ('5.  PLANIMETRÍA',                         '32'),
    ('     5.1 Esquema en bloques Front-office / Back-office', '32'),
    ('     5.2 Esquema de conexionado de equipos', '34'),
    ('     5.3 Diagrama de arquitectura por capas', '35'),
    ('     5.4 Diagrama Entidad-Relación',      '36'),
    ('     5.5 Diagrama de despliegue',         '37'),
    ('     5.6 Flujo de la reserva online',     '38'),
    ('     5.7 Mockups de pantallas principales', '39'),
    ('ANEXO A.  MANUAL DE USUARIO',             '41'),
]
for nombre, pag in indice:
    p = doc.add_paragraph()
    p.paragraph_format.tab_stops.add_tab_stop(Cm(15.5), alignment=4)  # right
    r = p.add_run(nombre + '\t' + pag)
    r.font.size = Pt(10)

add_page_break()

# ════════════════════════════════════════════════════════════════════════════
# 1. MEMORIA DESCRIPTIVA
# ════════════════════════════════════════════════════════════════════════════
h1('1. Memoria Descriptiva')

para(
    'La memoria descriptiva expone, sin entrar en justificaciones técnicas, '
    'qué se va a hacer, quién lo ordena, dónde se ejecutará, en qué consiste '
    'el encargo, quién lo va a realizar y cómo se va a realizar. Es el relato '
    'del proyecto.', align='justify')

# ── 1.1 ───────────────────────────────────────────────────────────────────────
h2('1.1 Datos generales del proyecto')

table(
    ['Concepto', 'Valor'],
    [
        ['Denominación', 'CarFleet ERP — Sistema de Gestión de Alquileres'],
        ['Versión', '1.0.0'],
        ['Sector empresarial', 'Alquiler de vehículos sin conductor (CNAE 7711)'],
        ['Ámbito geográfico', 'Comunidad Autónoma de Canarias — provincia de Santa Cruz de Tenerife'],
        ['Régimen fiscal aplicable', 'IGIC, tipo general 7%'],
        ['Idioma de la aplicación', 'Español (es-ES)'],
        ['Moneda', 'Euro (€)'],
        ['Fecha de redacción del proyecto', 'Mayo de 2026'],
    ],
    col_widths=[5, 10]
)

# ── 1.2 ───────────────────────────────────────────────────────────────────────
h2('1.2 ¿Quién lo ordena? Datos del cliente')

para(
    'Conforme a lo expuesto en el guion académico, los datos fiscales del '
    'ordenante (cliente que encarga el desarrollo) son los siguientes. Los '
    'valores entre corchetes deberán ser cumplimentados por el cliente real '
    'previa firma del contrato:', align='justify')

table(
    ['Campo', 'Valor'],
    [
        ['Razón social', 'CanaryDrive Rent a Car, S.L. (ejemplo orientativo)'],
        ['CIF', '[B-38XXXXXX] — la letra B corresponde a S.L.; el 38 a provincia de S/C de Tenerife'],
        ['Domicilio social', '[Calle, número, código postal, municipio]'],
        ['Municipio', 'San Cristóbal de La Laguna (38201)'],
        ['Provincia', 'Santa Cruz de Tenerife'],
        ['Comunidad Autónoma', 'Canarias'],
        ['Representante legal', '[Nombre y apellidos del administrador único o solidario]'],
        ['DNI del representante', '[XX.XXX.XXX-L]'],
        ['Email de contacto', '[contacto@canarydrive.example]'],
        ['Teléfono', '[+34 922 XX XX XX]'],
    ],
    col_widths=[5, 10]
)

para('Aclaración terminológica: ', bold=True)
para(
    'Para personas jurídicas (sociedades), se utiliza el CIF (Código de '
    'Identificación Fiscal). Para autónomos o personas físicas se utiliza '
    'el NIF, que coincide con el DNI más una letra de control. En el '
    'epígrafe 1.5 se reflejan los datos fiscales del desarrollador.', align='justify')

# ── 1.3 ───────────────────────────────────────────────────────────────────────
h2('1.3 ¿Dónde se va a ejecutar?')

para(
    'Se entiende por ejecución no la ubicación física del servidor (este '
    'aspecto se trata en la planimetría y en el pliego), sino los emplazamientos '
    'en los que la aplicación será utilizada por el personal del cliente. '
    'La aplicación se ejecutará en los siguientes puntos:', align='justify')

bullet([
    'Oficina central: [Avda. de la Trinidad, nº __, La Laguna, 38201].',
    'Mostrador del Aeropuerto Tenerife Norte (TFN).',
    'Mostrador del Aeropuerto Tenerife Sur (TFS).',
    'Taller asociado de mantenimiento: [Polígono Industrial Los Majuelos, nave __, La Laguna].',
    'Dispositivos móviles del personal de campo (tabletas y teléfonos) — modalidad de acceso web responsive.',
    'Acceso público vía Internet desde cualquier dispositivo del cliente final (formulario de reserva).',
])

# ── 1.4 ───────────────────────────────────────────────────────────────────────
h2('1.4 ¿En qué consiste el encargo?')

para(
    'El encargo consiste en el diseño, desarrollo, implantación, formación y '
    'puesta en marcha de un sistema ERP (Enterprise Resource Planning) propio '
    'para una empresa de alquiler de vehículos sin conductor con sede en '
    'Tenerife. El sistema debe cubrir la operativa diaria del negocio en sus '
    'diferentes áreas funcionales, debe ser usable desde distintas plataformas '
    '(escritorio, web responsive, dispositivos móviles) y debe contar con una '
    'opción descargable de instalación nativa.', align='justify')

h3('1.4.1 Valoración de la necesidad de una web')

para(
    'Antes de plantear ninguna decisión técnica, se analiza si el proyecto '
    'requiere componente web. La conclusión es afirmativa, con las siguientes '
    'justificaciones:', align='justify')

table(
    ['Necesidad', 'Justificación'],
    [
        ['Captación de clientes finales',
         'El 87% de las reservas de coches de alquiler en Canarias se realizan online (Exceltur, informe Perspectivas 2024). Sin web pública, la empresa queda excluida de este canal.'],
        ['Movilidad del personal',
         'El personal de mostrador en aeropuerto y el equipo de entrega/recogida necesitan acceder al sistema desde tabletas y móviles. Un único cliente de escritorio limita esta operativa.'],
        ['Reducción de carga administrativa',
         'Toda reserva captada por la web reduce en 8–12 minutos el tiempo de gestión por reserva del personal de mostrador (estudio interno de empresas similares).'],
        ['Disponibilidad 24/7',
         'La oficina cierra; la web no. Permite captar reservas fuera del horario laboral, especialmente de turismo internacional con husos horarios distintos.'],
        ['Cumplimiento de la LSSI-CE',
         'Una empresa que presta servicios de la sociedad de la información debe disponer de un sitio web con la información mínima exigida por la Ley 34/2002.'],
    ],
    col_widths=[5, 10]
)

para(
    'Por todo lo anterior, el proyecto incluye una aplicación web responsive '
    'que cubre tanto el back-office (acceso por personal autenticado) como un '
    'front-office público con catálogo de vehículos y flujo de reserva con '
    'pago integrado.', align='justify')

h3('1.4.2 Módulos a implementar')

para(
    'El sistema se estructura en siete módulos funcionales, cumpliendo '
    'sobradamente el mínimo de tres exigido:', align='justify')

modulos = [
    ('Panel Principal',
     'Cuadro de mando con KPIs en tiempo real: vehículos totales/disponibles, '
     'reservas activas, ingresos del mes, facturas vencidas, vehículos en '
     'mantenimiento, salidas previstas para hoy y reservas recientes.'),
    ('Gestión de Flota',
     'Alta, baja, edición y consulta de vehículos. Incluye: matrícula, marca, '
     'modelo, año, categoría, combustible, transmisión, plazas, tarifa diaria, '
     'kilometraje, estado operativo y fotografía.'),
    ('Reservas y Bookings',
     'Núcleo operativo. Implementa el ciclo de vida completo: PENDIENTE → '
     'CONFIRMADA → ACTIVA → COMPLETADA, con ramas CANCELADA y NO_PRESENTADO. '
     'Validación automática de solapamientos, vigencia del carnet del '
     'conductor y recálculo del importe.'),
    ('Facturación',
     'Generación automática de facturas a partir de la reserva con cálculo '
     'del IGIC al 7%. Estados: BORRADOR, ENVIADA, PAGADA, VENCIDA, CANCELADA, '
     'REEMBOLSADA. Soporte de varios métodos de pago.'),
    ('CRM (Clientes)',
     'Mantenimiento de la base de clientes con datos personales, dirección, '
     'datos del carnet de conducir con caducidad, historial completo de '
     'alquileres y puntos de fidelidad (1 punto = 1 €).'),
    ('Mantenimiento',
     'Registro de intervenciones de taller: tipo de servicio, fecha, coste, '
     'kilometraje al servicio, técnico, taller y alertas del próximo servicio.'),
    ('Usuarios y Permisos',
     'Restringido al rol Administrador. CRUD completo de cuentas, asignación '
     'de rol, cambio de contraseña, activación/desactivación. Auditoría del '
     'último acceso.'),
]
table(['#', 'Módulo', 'Función principal'],
      [[str(i + 1), m[0], m[1]] for i, m in enumerate(modulos)],
      col_widths=[1, 4, 10])

para('Modelo de roles y matriz de permisos:', bold=True)

table(
    ['Permiso', 'Admin', 'Gerente', 'Agente', 'Mecánico'],
    [
        ['Ver Panel', '✓', '✓', '✓', '✓'],
        ['Ver Flota', '✓', '✓', '✓', '✓'],
        ['Gestionar Flota', '✓', '✓', '—', '—'],
        ['Ver Reservas', '✓', '✓', '✓', '—'],
        ['Gestionar Reservas', '✓', '✓', '✓', '—'],
        ['Ver Facturación', '✓', '✓', '✓', '—'],
        ['Gestionar Facturación', '✓', '✓', '—', '—'],
        ['Ver Clientes', '✓', '✓', '✓', '—'],
        ['Gestionar Clientes', '✓', '✓', '✓', '—'],
        ['Ver Mantenimiento', '✓', '✓', '—', '✓'],
        ['Gestionar Mantenimiento', '✓', '✓', '—', '✓'],
        ['Gestionar Usuarios', '✓', '—', '—', '—'],
    ],
    col_widths=[6, 2.2, 2.2, 2.2, 2.2]
)

h3('1.4.3 Multiplataforma y descargable')

para(
    'El sistema se entrega en dos modalidades complementarias que cubren la '
    'totalidad de plataformas y casos de uso:', align='justify')

para('a) Aplicación de escritorio nativa (descargable):', bold=True)
bullet([
    'Compatible con Windows 10/11 (.msi), macOS Intel y Apple Silicon (.dmg) y Linux Debian/Ubuntu (.deb).',
    'Generada con jpackage del JDK 21: incluye la JVM embebida, el usuario final NO necesita tener Java instalado.',
    'Orientada al back-office: rendimiento óptimo, interfaz densa, atajos de teclado.',
])

para('b) Aplicación web responsive:', bold=True)
bullet([
    'Accesible desde cualquier navegador moderno (Chrome, Firefox, Safari, Edge).',
    'Diseño responsive (Bootstrap 5, mobile-first): se adapta automáticamente a PC, tableta y móvil.',
    'No requiere instalación.',
    'Incluye un front-office público (sin login) con catálogo de vehículos y reserva con pago integrado.',
])

# ── 1.5 ───────────────────────────────────────────────────────────────────────
h2('1.5 ¿Quién lo va a realizar? Datos del desarrollador')

table(
    ['Campo', 'Valor'],
    [
        ['Nombre y apellidos', 'Kiara Maldonado'],
        ['Régimen', 'Estudiante en prácticas / Autónoma (a determinar al firmar contrato)'],
        ['DNI / NIF', '[XX.XXX.XXX-L]'],
        ['Domicilio fiscal', '[Calle, número, código postal, municipio]'],
        ['Municipio', 'Santa Cruz de Tenerife / La Laguna'],
        ['Provincia', 'Santa Cruz de Tenerife'],
        ['Email profesional', 'contacto@kiaramaldonado.com'],
        ['Portfolio', 'kiaramaldonado.com'],
        ['Repositorio del proyecto', 'github.com/kiaramaldonado/car-rental-erp'],
    ],
    col_widths=[5, 10]
)

# ── 1.6 ───────────────────────────────────────────────────────────────────────
h2('1.6 ¿Cómo se va a realizar el encargo?')

para('a) Lenguaje y librerías principales:', bold=True)
table(
    ['Capa', 'Tecnología', 'Versión', 'Licencia'],
    [
        ['Lenguaje', 'Java', '21 LTS', 'GPLv2 + Classpath'],
        ['Build', 'Apache Maven', '3.9', 'Apache 2.0'],
        ['Backend / IoC', 'Spring Boot', '3.4.1', 'Apache 2.0'],
        ['ORM', 'Hibernate (Spring Data JPA)', '6.x', 'LGPL 2.1'],
        ['Base de datos', 'MySQL', '8.3', 'GPLv2'],
        ['Seguridad', 'Spring Security + BCrypt', '6.x', 'Apache 2.0'],
        ['UI escritorio', 'JavaFX (OpenJFX)', '21', 'GPLv2 + Classpath'],
        ['Tema escritorio', 'AtlantaFX (Primer Light)', '2.0.1', 'MIT'],
        ['Iconos', 'Ikonli FontAwesome 5', '12.3.1', 'Apache 2.0'],
        ['UI web', 'Thymeleaf + Bootstrap 5', '3.x + 5.3.3', 'Apache 2.0 + MIT'],
        ['Contenedores', 'Docker + Docker Compose', '24+', 'Apache 2.0'],
        ['Empaquetado nativo', 'jpackage (JDK)', 'incluido', 'GPL + Classpath'],
    ],
    col_widths=[3.5, 4, 2.5, 3.5]
)

para('b) Hardware del desarrollador (equipo de trabajo):', bold=True)
table(
    ['Concepto', 'Especificación'],
    [
        ['Equipo principal', 'MacBook Pro 13" M2 (Apple Silicon) o similar'],
        ['Memoria RAM', '16 GB unificada o similar'],
        ['Almacenamiento', 'SSD 512 GB o similar'],
        ['Sistema operativo', 'macOS Sequoia o similar / Ubuntu 24.04 LTS / Windows 11 Pro'],
        ['Conectividad', 'Wi-Fi 6 + Ethernet Gigabit (vía adaptador)'],
        ['Monitor externo', '27" 1440p — opcional para productividad'],
    ],
    col_widths=[5, 10]
)

para('c) Hardware del cliente (mínimo recomendado):', bold=True)
table(
    ['Concepto', 'Mínimo', 'Recomendado'],
    [
        ['Servidor', '2 vCPU x86_64 / 4 GB RAM / 40 GB SSD', '4 vCPU / 8 GB / 100 GB'],
        ['Puesto escritorio', 'Intel/AMD dual-core 2 GHz / 4 GB / 1366×768', 'Quad-core / 8 GB / 1920×1080'],
        ['Móvil/tablet', 'Cualquier dispositivo con navegador moderno', 'iPad o equivalente'],
        ['Red interna', '100 Mbps', '1 Gbps'],
    ],
    col_widths=[4.5, 5.5, 5]
)

para('d) Calendario de tareas:', bold=True)
table(
    ['Semana', 'Fase', 'Entregable'],
    [
        ['S1', 'Análisis y diseño', 'Toma de requisitos, modelo ER, diagrama de bloques'],
        ['S2-S3', 'Desarrollo Core', 'Dominio, puertos, servicios (sin frameworks)'],
        ['S4-S5', 'Desarrollo Infraestructura', 'JPA, BCrypt, autoconfig Spring'],
        ['S6-S8', 'Desarrollo Escritorio', 'JavaFX + AtlantaFX, 7 módulos funcionales'],
        ['S9-S10', 'Desarrollo Web', 'Thymeleaf + Bootstrap, back-office'],
        ['S11', 'Front-office público', 'Catálogo + reserva con pago'],
        ['S12', 'Empaquetado y despliegue', 'jpackage instaladores, Docker'],
        ['S13', 'QA y aceptación', 'Pruebas funcionales, pruebas de aceptación in situ'],
        ['S14', 'Formación e implantación', 'Sesiones por rol, puesta en marcha'],
        ['S15', 'Documentación final', 'Memoria, pliego, presupuesto, planos, manual'],
    ],
    col_widths=[2, 4, 9]
)

add_page_break()

# ════════════════════════════════════════════════════════════════════════════
# 2. MEMORIA JUSTIFICATIVA / TÉCNICA
# ════════════════════════════════════════════════════════════════════════════
h1('2. Memoria Justificativa / Técnica / de Cálculo')

para(
    'La presente memoria justifica el porqué de cada decisión técnica '
    'adoptada en el diseño del sistema, así como el marco normativo aplicable. '
    'Da validez legal y técnica al cómo se ha decidido hacer el proyecto, '
    'apoyándose en leyes, estándares y documentación pública.', align='justify')

h2('2.1 Justificación de la arquitectura')

para(
    'El sistema sigue una arquitectura hexagonal (Ports and Adapters), '
    'también conocida como Clean Architecture, propuesta por Alistair '
    'Cockburn en 2005 y popularizada por Robert C. Martin (2017). Se eligió '
    'frente a una arquitectura en capas tradicional o una arquitectura '
    'monolítica con framework por las siguientes razones:', align='justify')

bullet([
    'Desacoplamiento del dominio respecto de cualquier framework: el módulo "core" no contiene ninguna dependencia de Spring, Hibernate o JPA. Esto facilita el testing unitario sin levantar contexto y la migración futura entre tecnologías.',
    'Cumplimiento de los principios SOLID: en particular, el principio de Inversión de Dependencias (la D de SOLID), por el cual el dominio define interfaces (puertos) y la infraestructura las implementa.',
    'Posibilidad de tener varios clientes (JavaFX + Web + futuros REST/móvil) que reutilizan el 100% del dominio y los servicios.',
])

para('Estructura modular Maven adoptada:', bold=True)
code_block('''car-rental-erp/
├── core/             Dominio puro, sin frameworks
├── infrastructure/   Spring Boot + JPA + BCrypt + MySQL
├── presentation/     Aplicación de escritorio JavaFX
└── server/           Aplicación web Spring MVC + Thymeleaf''')

h2('2.2 Justificación del stack tecnológico')

table(
    ['Decisión', 'Justificación'],
    [
        ['Java 21 LTS',
         'Versión Long-Term Support hasta septiembre de 2031 (Eclipse Foundation Roadmap). Incluye virtual threads (JEP 444), pattern matching y jpackage como herramienta estándar para instaladores nativos.'],
        ['Spring Boot 3.4',
         'Estándar de facto en backend Java empresarial. Permite arrancar un servidor web embebido en un único JAR, inyección de dependencias declarativa y autoconfiguración. Versión 3.x requiere Java 17+, alineado con nuestra decisión de Java 21.'],
        ['MySQL 8',
         'Base de datos relacional madura, ampliamente conocida en PYMEs, con soporte nativo de utf8mb4. Frente a PostgreSQL, mejor disponibilidad de hosting económico en proveedores españoles (OVH, Hetzner). Frente a MariaDB, compatibilidad mejor probada con drivers oficiales.'],
        ['JavaFX 21',
         'Framework UI oficial multiplataforma para Java. Frente a Swing (obsoleto desde 2008) ofrece CSS, FXML declarativo y un sistema de propiedades reactivo. Frente a Electron (web embebida) consume 10× menos memoria y se distribuye en un único binario nativo.'],
        ['Thymeleaf',
         'Motor de plantillas server-side con sintaxis natural HTML. Permite a un diseñador trabajar las plantillas sin necesidad de levantar la aplicación. Integración nativa con Spring Boot y Spring Security.'],
        ['Bootstrap 5',
         'Framework CSS más utilizado del mundo (informe HTTP Archive 2024). Mobile-first por defecto, sin necesidad de jQuery, ESM-friendly. Garantiza responsive design en cualquier dispositivo sin necesidad de testear cada tamaño manualmente.'],
        ['BCrypt',
         'Algoritmo de hash de contraseñas adaptativo recomendado por OWASP. Con coste 10 tarda ~100 ms por verificación, lo que lo hace resistente a fuerza bruta y rainbow tables. Estándar industria desde 1999.'],
        ['Spring Security',
         'Marco de seguridad de referencia. Implementa autenticación, autorización por roles, protección CSRF, headers de seguridad y gestión de sesión sin escribir código a bajo nivel.'],
        ['Docker + Docker Compose',
         'Containerización de MySQL: reproducibilidad, sin instalación manual en cada equipo. El cliente recibe un único archivo docker-compose.yml.'],
        ['jpackage',
         'Herramienta oficial del JDK desde Java 14. Genera instaladores nativos con JVM embebida: .dmg (macOS), .msi (Windows) y .deb (Debian/Ubuntu). Cumple el requisito de "opción descargable" del enunciado.'],
    ],
    col_widths=[3, 12]
)

h2('2.3 Marco normativo aplicable')

para(
    'El proyecto se desarrolla bajo el ordenamiento jurídico español, con '
    'particularidades por estar el cliente domiciliado en la Comunidad '
    'Autónoma de Canarias. Se relacionan a continuación las normas de obligado '
    'cumplimiento:', align='justify')

h3('2.3.1 Protección de datos: LOPDGDD y RGPD')

bullet([
    'Reglamento (UE) 2016/679 del Parlamento Europeo y del Consejo, de 27 de abril de 2016 (RGPD). Aplicable desde el 25/05/2018.',
    'Ley Orgánica 3/2018, de 5 de diciembre, de Protección de Datos Personales y garantía de los derechos digitales (LOPDGDD). BOE núm. 294, de 06/12/2018.',
    'Directiva (UE) 2019/770 sobre contratos de suministro de contenidos y servicios digitales.',
])

para('Medidas técnicas implementadas en CarFleet ERP para cumplir RGPD:', bold=True)
table(
    ['Principio', 'Implementación'],
    [
        ['Minimización (art. 5.1.c)', 'Solo se solicitan datos necesarios para el contrato: nombre, contacto, DNI, carnet, dirección de facturación.'],
        ['Confidencialidad (art. 5.1.f)', 'Contraseñas con BCrypt, HTTPS obligatorio en producción, cifrado en reposo del servidor.'],
        ['Integridad', 'Restricciones UNIQUE y FK en MySQL. Backups cifrados con GPG.'],
        ['Plazo de conservación (art. 5.1.e)', '6 años para datos fiscales (Código de Comercio); supresión a petición para el resto.'],
        ['Derecho de acceso (art. 15)', 'Exportación CSV/JSON de los datos del cliente bajo petición a rgpd@cliente.es.'],
        ['Derecho de rectificación (art. 16)', 'Personal autorizado puede actualizar los datos desde el módulo CRM.'],
        ['Derecho de supresión (art. 17)', 'Eliminación del cliente; las facturas se anonimizan en cumplimiento de la obligación fiscal.'],
        ['Derecho de portabilidad (art. 20)', 'Exportación en formato JSON estructurado.'],
        ['Información (art. 13)', 'Política de privacidad publicada en /public/privacidad. Casillas de consentimiento obligatorias antes de cada reserva.'],
        ['Brecha de seguridad (art. 33)', 'Notificación a AEPD en plazo máximo de 72 horas desde la detección.'],
    ],
    col_widths=[5, 10]
)

h3('2.3.2 Régimen Económico-Fiscal de Canarias: IGIC')

bullet([
    'Ley 20/1991, de 7 de junio, de modificación de los aspectos fiscales del Régimen Económico Fiscal de Canarias.',
    'Decreto 268/2011, de 4 de agosto, por el que se aprueba el Reglamento de gestión de los tributos derivados del Régimen Económico y Fiscal de Canarias.',
    'Tipo general del IGIC vigente: 7% (Disposición Transitoria de la Ley 7/2024 de Presupuestos Generales de la CAC).',
    'Real Decreto 1619/2012, de 30 de noviembre, por el que se aprueba el Reglamento de facturación.',
])

para(
    'El módulo de Facturación de CarFleet ERP calcula el IGIC al 7% de '
    'forma automática a partir de la base imponible. La factura emitida '
    'muestra subtotal, tipo de IGIC, importe del IGIC y total, cumpliendo '
    'con los requisitos del art. 6 del Reglamento de facturación.', align='justify')

h3('2.3.3 Otra normativa de aplicación')

bullet([
    'Ley 34/2002, de 11 de julio, de Servicios de la Sociedad de la Información y de Comercio Electrónico (LSSI-CE). Obliga a publicar información del prestador y aviso legal en la web pública.',
    'Real Decreto Legislativo 1/2007, de 16 de noviembre (Texto Refundido de la Ley General de Defensa de Consumidores y Usuarios). Aplicable a la contratación a distancia (reserva online).',
    'Código de Comercio (Real Decreto de 22 de agosto de 1885). Obligación de conservación de documentos contables y facturas por 6 años (art. 30).',
    'Ley 58/2003, de 17 de diciembre, General Tributaria. Obligaciones de facturación y conservación.',
    'Reglamento (UE) 2022/2554 (DORA, Digital Operational Resilience Act). Aplicable si en futuras versiones se integra una pasarela de pago bajo la normativa de servicios financieros digitales.',
])

h2('2.4 Estándares técnicos aplicados')

bullet([
    'ISO/IEC 25010:2011 — Modelo de calidad del software (mantenibilidad, fiabilidad, eficiencia, seguridad, portabilidad).',
    'ISO/IEC 27001 — Sistema de gestión de la seguridad de la información (orientativo, no certificación obligatoria a nivel PYME).',
    'PCI DSS (Payment Card Industry Data Security Standard) — Aplicable si el cliente integra pasarela de pago real. CarFleet ERP no almacena datos de tarjeta, lo que sitúa al cliente en el ámbito SAQ-A (mínima exigencia).',
    'OWASP Top 10 (2021) — Guía de las 10 vulnerabilidades web más críticas. CarFleet ERP mitiga A01 (control de acceso), A02 (fallos criptográficos: BCrypt), A03 (inyección: queries parametrizadas), A05 (configuración: CSRF tokens), A07 (autenticación: sesiones).',
    'WCAG 2.1 nivel AA — Accesibilidad web. Bootstrap 5 cumple por defecto la mayoría de criterios; contraste y semántica HTML revisados.',
    'RFC 7519 (JWT), RFC 8252 (OAuth para apps nativas) — Aplicables a futura API REST móvil.',
])

add_page_break()

# ════════════════════════════════════════════════════════════════════════════
# 3. PLIEGO DE CONDICIONES
# ════════════════════════════════════════════════════════════════════════════
h1('3. Pliego de Condiciones')

para(
    'El presente pliego cubre todos los aspectos legales y técnicos de la '
    'relación entre las tres partes intervinientes: quién encarga (cliente), '
    'quién proyecta y quién ejecuta (en este caso ambos roles los asume el '
    'desarrollador). Es de obligado cumplimiento para ambas partes.', align='justify')

h2('3.1 Condiciones generales')

bullet([
    'Las dos partes contratantes (cliente y desarrollador) suscribirán contrato privado adjunto al presente pliego antes del inicio de los trabajos.',
    'El plazo de ejecución total estimado es de 15 semanas a contar desde la firma del contrato.',
    'Cualquier modificación del alcance se documentará por escrito mediante anexo al contrato, indicando impacto en plazo y presupuesto.',
    'La propiedad intelectual del código fuente se rige por lo dispuesto en el epígrafe 3.4.',
    'En caso de unión temporal de empresas (UTE) o subcontratación de alguna fase, se notificará al cliente con un mínimo de 15 días de antelación.',
])

h2('3.2 Condiciones técnicas')

para('Requisitos del servidor de producción:', bold=True)
bullet([
    'Sistema operativo: Ubuntu Server 24.04 LTS o equivalente.',
    'Recursos mínimos: 4 vCPU x86_64, 8 GB RAM, 100 GB SSD.',
    'JVM: Eclipse Temurin 21 LTS.',
    'Base de datos: MySQL 8.3 (puerto interno 3306, no expuesto a Internet).',
    'Reverse proxy: Nginx 1.24 con certificado TLS válido (Let\'s Encrypt aceptable).',
    'Backup diario cifrado con GPG, retención mínima 30 días.',
])

para('Requisitos de los puestos cliente:', bold=True)
bullet([
    'Escritorio: Windows 10+, macOS 11+ o Ubuntu 22.04+. La JVM viene incluida en el instalador.',
    'Móvil/tablet: cualquier navegador moderno (Chrome 100+, Safari 15+, Firefox 100+, Edge 100+).',
    'Conectividad: LAN, Wi-Fi o conexión VPN al servidor.',
])

para('Características técnicas del trabajo:', bold=True)
bullet([
    'El código se entregará en un repositorio Git privado con permiso de acceso para el cliente.',
    'Cada despliegue a producción quedará trazado mediante tag de versión semántica (MAJOR.MINOR.PATCH).',
    'Cobertura mínima de pruebas funcionales: 80% de los flujos críticos (login, reserva, facturación).',
    'El cliente recibirá la totalidad de la documentación técnica (incluida la presente).',
])

h2('3.3 Condiciones económicas. Hitos de pago')

para(
    'El abono se realizará por hitos contra entregables verificables, '
    'conforme a la siguiente tabla:', align='justify')

table(
    ['Hito', 'Entregable', '% del total', 'Importe (€)'],
    [
        ['H1', 'Firma del contrato y kick-off', '30 %', '20.045,89'],
        ['H2', 'Entrega beta: backend + escritorio funcionando', '30 %', '20.045,89'],
        ['H3', 'Entrega web pública + back-office web', '25 %', '16.704,91'],
        ['H4', 'Acta de recepción tras pruebas de aceptación', '15 %', '10.022,95'],
        ['', 'TOTAL', '100 %', '66.819,64'],
    ],
    col_widths=[1.5, 6, 2.5, 3]
)

para(
    'Forma de pago: transferencia bancaria a la cuenta indicada por el '
    'desarrollador. Plazo máximo de 30 días naturales desde la emisión de '
    'cada factura. El retraso en el pago devengará intereses conforme a la '
    'Ley 3/2004, de 29 de diciembre, por la que se establecen medidas de '
    'lucha contra la morosidad en las operaciones comerciales.', align='justify')

h2('3.4 Condiciones legales y de propiedad intelectual')

bullet([
    'El cliente adquiere licencia perpetua de uso no exclusiva del software para sus operaciones internas, sin límite de número de usuarios.',
    'El código fuente íntegro se entrega al cliente al cierre del contrato y queda depositado en escrow ante notario.',
    'Las dependencias de terceros (Spring, MySQL, JavaFX, etc.) mantienen sus respectivas licencias open-source (Apache 2.0, MIT, GPL con classpath exception). El cliente acepta las condiciones derivadas.',
    'Queda prohibida la redistribución del software a terceros sin autorización expresa del desarrollador.',
    'El desarrollador podrá publicar el proyecto en su portfolio profesional indicando al cliente como referencia.',
    'Confidencialidad: el desarrollador se obliga a no revelar información sensible del negocio del cliente (datos de clientes, tarifas, estrategia comercial) durante la vigencia del contrato y los 5 años posteriores.',
])

h2('3.5 Garantía y mantenimiento')

para(
    'Se otorga garantía de funcionamiento por 12 meses desde la firma del '
    'acta de recepción. Quedan cubiertas las correcciones de bugs imputables '
    'al desarrollador. Quedan excluidos: fallos de hardware del cliente, '
    'modificaciones realizadas por terceros, mal uso del sistema y daños '
    'por fuerza mayor.', align='justify')

para('Tiempos máximos de respuesta a incidencias durante la garantía:', bold=True)
table(
    ['Severidad', 'Descripción', 'Tiempo de respuesta'],
    [
        ['Crítica', 'Sistema inoperativo para todos los usuarios', '4 horas laborables'],
        ['Grave', 'Un módulo afectado; operativa global mantenida', '24 horas laborables'],
        ['Menor', 'Defecto cosmético, mejora menor', '5 días laborables'],
    ],
    col_widths=[2.5, 8, 4]
)

para('Niveles de mantenimiento anual ofrecidos tras la garantía:', bold=True)
table(
    ['Nivel', 'Cobertura', 'Coste anual'],
    [
        ['Básico', 'Parches de seguridad + correctivo crítico', '600 €'],
        ['Estándar', '+ Soporte telefónico 9-18 L-V + actualizaciones menores', '1.800 €'],
        ['Premium', '+ Soporte 24/7 + 2 personalizaciones/año + monitorización proactiva', '4.500 €'],
    ],
    col_widths=[2.5, 9, 3]
)

para('Sobre la siniestralidad:', bold=True)
para(
    'En proyectos de mayor envergadura con subcontratación, el contratista '
    'principal asume la responsabilidad de los daños generados por sus '
    'subcontratistas. En el presente proyecto, dado que el desarrollo lo '
    'asume un único profesional, no aplican cláusulas de siniestralidad '
    'por subcontratas. En caso de futura UTE (Unión Temporal de Empresas) '
    'para complementar capacidades, se firmaría anexo específico.', align='justify')

add_page_break()

# ════════════════════════════════════════════════════════════════════════════
# 4. PRESUPUESTO
# ════════════════════════════════════════════════════════════════════════════
h1('4. Presupuesto')

h2('4.1 Bases del presupuesto')

para(
    'El presupuesto se estructura en capítulos y partidas con literalidad '
    'máxima, conforme a la práctica habitual en proyectos de ingeniería. '
    'Cada partida especifica el elemento o servicio concreto que se '
    'presupuesta (por ejemplo, no se indica "ordenador", sino "MacBook Pro '
    '13″ M2 con 16 GB RAM o equivalente"). Cada partida se compone de:',
    align='justify')

bullet([
    'Materiales: precio del elemento concreto.',
    'Mano de obra: horas necesarias para ejecutar esa partida, multiplicadas por la tarifa del perfil correspondiente.',
    'Medios auxiliares: herramientas y elementos necesarios cuyo coste se imputa proporcionalmente a su vida útil (vida útil ÷ precio = coste atribuible).',
    'Costes directos: derivados de aplicación directa, no específicos del trabajo concreto.',
    'Costes indirectos: 1-2% de la suma de los anteriores (oficina, suministros, gestoría).',
])

para('Tarifas horarias aplicadas (€/hora, mercado canario mayo 2026):', bold=True)
table(
    ['Perfil', '€/h'],
    [
        ['Arquitecto de Software Senior', '60'],
        ['Desarrollador Backend Java/Spring', '35'],
        ['Desarrollador Frontend JavaFX/Web', '35'],
        ['Diseñador UX/UI', '40'],
        ['QA / Tester', '30'],
        ['DevOps / Despliegue', '45'],
        ['Jefe de Proyecto', '55'],
    ],
    col_widths=[8, 3]
)

h2('4.2 Capítulos y partidas')

# ── Cap I ────────────────────────────────────────────────────────────────────
h3('Capítulo I: Análisis y diseño')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['I.1', 'Recogida de requisitos con el cliente (entrevistas, casos de uso)', '16 h', '55,00 €', '880,00'],
        ['I.2', 'Diseño de arquitectura hexagonal de 4 módulos Maven', '24 h', '60,00 €', '1.440,00'],
        ['I.3', 'Modelado Entidad-Relación de la base de datos (7 entidades, FK, índices)', '12 h', '60,00 €', '720,00'],
        ['I.4', 'Diseño UX: wireframes de las 9 pantallas principales (escritorio + web)', '24 h', '40,00 €', '960,00'],
        ['', 'Subtotal Capítulo I', '76 h', '', '4.000,00'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── Cap II ───────────────────────────────────────────────────────────────────
h3('Capítulo II: Desarrollo Backend')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['II.1', 'Módulo Core: 7 entidades de dominio, 5 puertos, 5 servicios con reglas de negocio', '56 h', '35,00 €', '1.960,00'],
        ['II.2', 'Módulo Infraestructura: implementación de puertos con Spring Data JPA + MySQL', '32 h', '35,00 €', '1.120,00'],
        ['II.3', 'Subsistema de seguridad: Spring Security + BCrypt + matriz de permisos', '24 h', '60,00 €', '1.440,00'],
        ['II.4', 'Endpoints REST preparados para futura app móvil', '16 h', '35,00 €', '560,00'],
        ['', 'Subtotal Capítulo II', '128 h', '', '5.080,00'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── Cap III ──────────────────────────────────────────────────────────────────
h3('Capítulo III: Desarrollo Frontend Escritorio (JavaFX)')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['III.1', 'Layout principal y sidebar de navegación con AtlantaFX', '16 h', '35,00 €', '560,00'],
        ['III.2', 'Módulo Gestión de Flota: tabla + CRUD + imágenes', '18 h', '35,00 €', '630,00'],
        ['III.3', 'Módulo Reservas: ciclo de vida completo + validaciones', '24 h', '35,00 €', '840,00'],
        ['III.4', 'Módulo Facturación: generación + IGIC + cobro', '18 h', '35,00 €', '630,00'],
        ['III.5', 'Módulo CRM: cliente + historial + fidelidad', '16 h', '35,00 €', '560,00'],
        ['III.6', 'Módulo Mantenimiento: registros + alertas', '14 h', '35,00 €', '490,00'],
        ['III.7', 'Módulo Usuarios: CRUD admin', '10 h', '35,00 €', '350,00'],
        ['III.8', 'Login + sesión + aplicación de permisos en UI', '14 h', '35,00 €', '490,00'],
        ['III.9', 'Estilos CSS y tema visual (modo claro + claro)', '16 h', '40,00 €', '640,00'],
        ['', 'Subtotal Capítulo III', '146 h', '', '5.190,00'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── Cap IV ───────────────────────────────────────────────────────────────────
h3('Capítulo IV: Desarrollo Frontend Web (Thymeleaf + Bootstrap)')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['IV.1', 'Layout responsive base con Bootstrap 5 mobile-first', '12 h', '35,00 €', '420,00'],
        ['IV.2', 'Front-office público: landing + catálogo + filtros', '20 h', '35,00 €', '700,00'],
        ['IV.3', 'Flujo de reserva con pago integrado', '28 h', '35,00 €', '980,00'],
        ['IV.4', 'Back-office web: 7 módulos con navegación', '40 h', '35,00 €', '1.400,00'],
        ['IV.5', 'Login + integración con Spring Security', '12 h', '35,00 €', '420,00'],
        ['IV.6', 'Política de privacidad y consentimientos RGPD', '6 h', '55,00 €', '330,00'],
        ['', 'Subtotal Capítulo IV', '118 h', '', '4.250,00'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── Cap V ────────────────────────────────────────────────────────────────────
h3('Capítulo V: DevOps y empaquetado')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['V.1', 'Contenedorización de MySQL con Docker Compose', '8 h', '45,00 €', '360,00'],
        ['V.2', 'Configuración Maven multi-módulo + BuildKit cache', '12 h', '45,00 €', '540,00'],
        ['V.3', 'Empaquetado nativo con jpackage (.dmg, .msi, .deb)', '16 h', '45,00 €', '720,00'],
        ['V.4', 'Script run.sh con detección de plataforma', '8 h', '45,00 €', '360,00'],
        ['', 'Subtotal Capítulo V', '44 h', '', '1.980,00'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── Cap VI ───────────────────────────────────────────────────────────────────
h3('Capítulo VI: QA y pruebas')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['VI.1', 'Pruebas funcionales por módulo', '48 h', '30,00 €', '1.440,00'],
        ['VI.2', 'Pruebas de integración escritorio ↔ BD', '16 h', '30,00 €', '480,00'],
        ['VI.3', 'Pruebas web responsive multi-dispositivo', '24 h', '30,00 €', '720,00'],
        ['VI.4', 'Pruebas de seguridad (auth, RBAC, CSRF, SQL injection)', '16 h', '30,00 €', '480,00'],
        ['VI.5', 'Corrección de bugs detectados en QA', '32 h', '35,00 €', '1.120,00'],
        ['', 'Subtotal Capítulo VI', '136 h', '', '4.240,00'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── Cap VII ──────────────────────────────────────────────────────────────────
h3('Capítulo VII: Documentación')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['VII.1', 'Memoria descriptiva y técnica', '24 h', '55,00 €', '1.320,00'],
        ['VII.2', 'Pliego de condiciones', '12 h', '55,00 €', '660,00'],
        ['VII.3', 'Manual de usuario por rol (4 roles + público)', '32 h', '55,00 €', '1.760,00'],
        ['VII.4', 'Planimetría: diagramas de bloques, red, ER, despliegue', '16 h', '60,00 €', '960,00'],
        ['', 'Subtotal Capítulo VII', '84 h', '', '4.700,00'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── Cap VIII ─────────────────────────────────────────────────────────────────
h3('Capítulo VIII: Gestión del proyecto')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['VIII.1', 'Reuniones de seguimiento (15 semanales × 1 h × 2 personas)', '40 h', '55,00 €', '2.200,00'],
        ['VIII.2', 'Coordinación del equipo y planificación', '24 h', '55,00 €', '1.320,00'],
        ['VIII.3', 'Reporting al cliente, gestión de cambios', '16 h', '55,00 €', '880,00'],
        ['', 'Subtotal Capítulo VIII', '80 h', '', '4.400,00'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── Cap IX ───────────────────────────────────────────────────────────────────
h3('Capítulo IX: Medios materiales y costes directos imputables')

table(
    ['Nº', 'Partida', 'Cantidad', 'Precio Unit.', 'Importe (€)'],
    [
        ['IX.1', 'MacBook Pro 13″ M2 con 16 GB RAM y 512 GB SSD o similar — uso parcial (vida útil 4 años, proyecto 4 meses ⇒ 1/12)', '1 ud × 1/12', '1.800,00 €', '150,00'],
        ['IX.2', 'Licencia IntelliJ IDEA Ultimate o similar (anual prorrateado 4 meses)', '1/3 año', '599,00 €', '199,67'],
        ['IX.3', 'Servidor de desarrollo (instancia OVH 4 vCPU/8 GB) — 4 meses', '4 meses', '60,00 €', '240,00'],
        ['IX.4', 'Suministros oficina (electricidad, conectividad)', 'p.a.', '50,00 €', '200,00'],
        ['IX.5', 'Costes indirectos (2% sobre coste directo)', '—', '—', '600,00'],
        ['', 'Subtotal Capítulo IX', '', '', '1.389,67'],
    ],
    col_widths=[1, 8, 1.5, 2, 2.5]
)

# ── 4.3 P.E.M ────────────────────────────────────────────────────────────────
h2('4.3 Hoja resumen — Presupuesto de Ejecución Material (P.E.M.)')

table(
    ['Capítulo', 'Denominación', 'Importe (€)'],
    [
        ['I',    'Análisis y diseño',                            '4.000,00'],
        ['II',   'Desarrollo Backend',                           '5.080,00'],
        ['III',  'Desarrollo Frontend Escritorio',               '5.190,00'],
        ['IV',   'Desarrollo Frontend Web',                      '4.250,00'],
        ['V',    'DevOps y empaquetado',                         '1.980,00'],
        ['VI',   'QA y pruebas',                                 '4.240,00'],
        ['VII',  'Documentación',                                '4.700,00'],
        ['VIII', 'Gestión del proyecto',                         '4.400,00'],
        ['IX',   'Medios materiales y costes directos',          '1.389,67'],
        ['',     'Σ  PRESUPUESTO DE EJECUCIÓN MATERIAL (P.E.M.)','35.229,67'],
    ],
    col_widths=[2, 9, 4]
)

# ── 4.4 GG + BI ──────────────────────────────────────────────────────────────
h2('4.4 Gastos generales y beneficio industrial')

para(
    'Sobre el P.E.M. se aplican los siguientes porcentajes, conforme a la '
    'práctica habitual en proyectos de ingeniería:', align='justify')

table(
    ['Concepto', '%', 'Importe (€)'],
    [
        ['Presupuesto de Ejecución Material (P.E.M.)', '—', '35.229,67'],
        ['Gastos Generales (oficina, gestoría, seguros) — 13%', '13 %', '4.579,86'],
        ['Beneficio Industrial — 6%', '6 %', '2.113,78'],
        ['Σ  PRESUPUESTO DE CONTRATA (sin impuestos)', '—', '41.923,31'],
    ],
    col_widths=[9, 2, 4]
)

# ── 4.5 PEC + IGIC ───────────────────────────────────────────────────────────
h2('4.5 Presupuesto de Contrata e IGIC')

para(
    'El IGIC (tipo general del 7%) lo cobra el desarrollador y lo ingresa '
    'a la Agencia Tributaria Canaria; se suma al Presupuesto de Contrata '
    'para obtener el importe total a satisfacer por el cliente.', align='justify')

table(
    ['Concepto', '%', 'Importe (€)'],
    [
        ['Presupuesto de Contrata', '—', '41.923,31'],
        ['IGIC (tipo general)', '7 %', '2.934,63'],
        ['Σ  PRESUPUESTO TOTAL DEL PROYECTO', '—', '44.857,94'],
    ],
    col_widths=[9, 2, 4]
)

para(
    'A los efectos contractuales, el presupuesto que asume el cliente es el '
    'Presupuesto Total (P.E.M. + GG + BI + IGIC) = 44.857,94 €. Cualquier '
    'desviación derivada de cambios de alcance se documentará por escrito y '
    'se facturará por unidad de obra adicional según las tarifas del epígrafe '
    '4.1.', align='justify')

para('Nota sobre tipología de partidas:', bold=True)
para(
    'Todas las partidas anteriores son partidas alzadas a justificar: el '
    'desarrollador acredita mediante registro horario que efectivamente se '
    'invirtieron las horas presupuestadas. Las partidas alzadas sin '
    'justificación (cerradas) se reservan para conceptos de pequeña cuantía '
    'cuya descomposición no aporta valor (suministros, fungibles).', align='justify')

add_page_break()

# ════════════════════════════════════════════════════════════════════════════
# 5. PLANIMETRÍA
# ════════════════════════════════════════════════════════════════════════════
h1('5. Planimetría')

para(
    'La planimetría incluye los esquemas y diagramas que representan, no '
    'solo el flujo de la aplicación, sino también las pantallas, su '
    'estructura, los colores y las relaciones entre componentes.', align='justify')

h2('5.1 Esquema en bloques Front-office / Back-office')

para(
    'El sistema se divide en dos grandes bloques funcionales, conforme '
    'a la división clásica entre lo orientado al cliente final y lo orientado '
    'al personal interno:', align='justify')

code_block('''╔══════════════════════════════════════════════════════════════════════╗
║                          CARFLEET ERP                                ║
║                    Sistema Cliente-Servidor                          ║
╚══════════════════════════════════════════════════════════════════════╝

┌──────────────────────────────────────────────────────────────────────┐
│                          FRONT-OFFICE                                │
│             (orientado al cliente final / público)                   │
│                                                                      │
│   ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐      │
│   │   Página de     │  │    Catálogo     │  │   Reserva con   │      │
│   │     inicio      │  │   con filtros   │  │   pago online   │      │
│   │  /public/       │  │  /public/       │  │  /public/       │      │
│   │                 │  │   catalogo      │  │   reservar/{id} │      │
│   └─────────────────┘  └─────────────────┘  └─────────────────┘      │
│                                                                      │
│   ┌─────────────────┐  ┌─────────────────┐                           │
│   │  Confirmación   │  │  Política de    │                           │
│   │  de reserva     │  │  privacidad     │                           │
│   │                 │  │  (LOPD / RGPD)  │                           │
│   └─────────────────┘  └─────────────────┘                           │
└──────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│                           BACK-OFFICE                                │
│           (orientado a empleados — autenticación obligatoria)        │
│                                                                      │
│  ┌─────────────────────────────────────────────────────────────┐     │
│  │              CLIENTE WEB (navegador, móvil OK)              │     │
│  │  Dashboard · Flota · Reservas · Facturación · CRM ·         │     │
│  │  Mantenimiento · Usuarios                                   │     │
│  └─────────────────────────────────────────────────────────────┘     │
│                                                                      │
│  ┌─────────────────────────────────────────────────────────────┐     │
│  │           CLIENTE ESCRITORIO (JavaFX nativo)                │     │
│  │  Dashboard · Flota · Reservas · Facturación · CRM ·         │     │
│  │  Mantenimiento · Usuarios                                   │     │
│  │  (orientado a gerencia, mayor productividad)                │     │
│  └─────────────────────────────────────────────────────────────┘     │
└──────────────────────────────────────────────────────────────────────┘''')

h2('5.2 Esquema de conexionado de equipos')

para(
    'Despliegue de red con servidores, clientes y elementos de seguridad '
    '(firewall, reverse proxy, VPN). Los clientes públicos llegan por '
    'Internet vía HTTPS; los clientes de back-office móvil acceden por '
    'Internet o desde la LAN interna; los puestos de escritorio se '
    'conectan por VPN o LAN privada.', align='justify')

code_block('''                                INTERNET
                                   │
                  ┌────────────────┴────────────────┐
                  │                                 │
            ┌─────▼──────┐                  ┌───────▼────────┐
            │  CLIENTES  │                  │   EMPLEADOS    │
            │ (públicos) │                  │  EN MOVILIDAD  │
            │  Móviles   │                  │  Tablet/móvil  │
            └─────┬──────┘                  └───────┬────────┘
                  │                                 │
                  └────────────────┬────────────────┘
                                   │  HTTPS (443)
                                   ▼
                  ┌────────────────────────────────┐
                  │       NGINX REVERSE PROXY      │
                  │    (TLS termination + WAF)     │
                  │     Let's Encrypt SSL cert     │
                  └────────────────┬───────────────┘
                                   │
                              FIREWALL
                          ┌─────────────┐
                          │  iptables / │
                          │   ufw rule  │
                          │ allow 8080  │
                          │ from 127/8  │
                          └──────┬──────┘
                                 │  HTTP local (8080)
                                 ▼
                  ┌────────────────────────────────┐
                  │   SERVIDOR APLICACIÓN WEB      │
                  │   Spring Boot 3.4.1            │
                  │   Puerto interno 8080          │
                  │   Java 21 LTS                  │
                  └────────────────┬───────────────┘
                                   │
                                   │  JDBC (3306, red privada)
                                   ▼
                  ┌────────────────────────────────┐
                  │       SERVIDOR MYSQL 8.3       │
                  │   utf8mb4 / Atlantic/Canary    │
                  │   Backups cifrados a S3        │
                  └────────────────────────────────┘
                                   ▲
                                   │  JDBC (3306, VPN)
                                   │
        ┌──────────────────────────┴────────────────┐
        │                                           │
┌───────┴────────┐                          ┌───────┴────────┐
│  PUESTO BACK   │                          │  PUESTO BACK   │
│  OFFICE Mac    │                          │  OFFICE Win    │
│  JavaFX nativo │                          │  JavaFX nativo │
│  Gerencia      │                          │  Mostrador     │
└────────────────┘                          └────────────────┘

         ┌─── Red LAN privada (192.168.x.x) ───┐
         │                                     │
         │   Acceso solo desde IPs autorizadas │
         │   Conexión VPN obligatoria si       │
         │   se accede desde fuera             │
         └─────────────────────────────────────┘''')

para('Reglas de firewall aplicadas:', bold=True)
table(
    ['Origen', 'Puerto destino', 'Protocolo', 'Acción'],
    [
        ['Internet', '80 (HTTP)', 'TCP', 'Allow → redirige a 443'],
        ['Internet', '443 (HTTPS)', 'TCP', 'Allow'],
        ['Internet', '8080', 'TCP', 'Deny'],
        ['Internet', '3306', 'TCP', 'Deny'],
        ['LAN privada', '3306', 'TCP', 'Allow (solo escritorio)'],
        ['IPs administración', '22 (SSH)', 'TCP', 'Allow'],
        ['Cualquiera', 'ICMP', 'ICMP', 'Allow (ping)'],
    ],
    col_widths=[4, 3, 2, 5]
)

h2('5.3 Diagrama de arquitectura por capas')

code_block('''                ╔═══════════════════════════════════════╗
                ║         CAPA DE PRESENTACIÓN          ║
                ║                                       ║
   USUARIO ────►║  · JavaFX (escritorio)                ║
                ║  · Spring MVC + Thymeleaf (web)       ║
                ║  · (futuro: REST API → móvil)         ║
                ╚═══════════════════╤═══════════════════╝
                                    │ usa
                                    ▼
                ╔═══════════════════════════════════════╗
                ║              CAPA CORE                ║
                ║         (lógica de negocio)           ║
                ║                                       ║
                ║  domain/    Vehicle, Reservation,...  ║
                ║  ports/     XxxRepository (interface) ║
                ║  services/  Reglas de negocio         ║
                ║                                       ║
                ║  ─── SIN dependencias externas ───    ║
                ╚═══════════════════╤═══════════════════╝
                                    │ implementan
                                    ▼
                ╔═══════════════════════════════════════╗
                ║       CAPA DE INFRAESTRUCTURA         ║
                ║                                       ║
                ║  · Spring Data JPA (repositorios)     ║
                ║  · Hibernate (ORM)                    ║
                ║  · BCrypt (hash contraseñas)          ║
                ║  · Spring Security (auth)             ║
                ║  · Configuración de beans             ║
                ╚═══════════════════╤═══════════════════╝
                                    │ persiste en
                                    ▼
                ╔═══════════════════════════════════════╗
                ║              MYSQL 8.3                ║
                ║          (base de datos)              ║
                ╚═══════════════════════════════════════╝''')

h2('5.4 Diagrama Entidad-Relación')

code_block('''┌──────────────────────┐           ┌──────────────────────┐
│        USERS         │           │      CUSTOMERS       │
│──────────────────────│           │──────────────────────│
│ id            BIGINT │ PK        │ id            BIGINT │ PK
│ username      VARCHAR│ UNIQUE    │ first_name    VARCHAR│
│ password_hash VARCHAR│           │ last_name     VARCHAR│
│ full_name     VARCHAR│           │ email         VARCHAR│ UNIQUE
│ email         VARCHAR│           │ phone         VARCHAR│
│ role          VARCHAR│           │ address       VARCHAR│
│ active        BOOL   │           │ city          VARCHAR│
│ last_login_at DATETME│           │ country       VARCHAR│
│ created_at    DATETME│           │ driver_license VARCHR│ UNIQUE
│ updated_at    DATETME│           │ license_expiry DATE  │
└──────────────────────┘           │ date_of_birth DATE   │
                                   │ loyalty_points INT   │
                                   │ created_at    DATETME│
                                   │ updated_at    DATETME│
                                   └──────────┬───────────┘
                                              │ 1
                                              │ N
┌──────────────────────┐           ┌──────────▼───────────┐
│      VEHICLES        │           │    RESERVATIONS      │
│──────────────────────│           │──────────────────────│
│ id            BIGINT │ PK        │ id            BIGINT │ PK
│ make          VARCHAR│           │ reservation_# VARCHAR│ UNIQUE
│ model         VARCHAR│      1   N│ customer_id   BIGINT │ FK ──► CUSTOMERS
│ year          INT    │◄──────────┤ vehicle_id    BIGINT │ FK ──► VEHICLES
│ license_plate VARCHAR│ UNIQUE    │ start_date    DATE   │
│ color         VARCHAR│           │ end_date      DATE   │
│ category      VARCHAR│           │ pickup_loc    VARCHAR│
│ fuel_type     VARCHAR│           │ return_loc    VARCHAR│
│ transmission  VARCHAR│           │ status        VARCHAR│
│ seats         INT    │           │ daily_rate    DECIMAL│
│ daily_rate    DECIMAL│           │ total_amount  DECIMAL│
│ status        VARCHAR│           │ extra_charges DECIMAL│
│ mileage       INT    │           │ discount      DECIMAL│
│ image_url     VARCHAR│           │ notes         TEXT   │
│ notes         TEXT   │           │ created_at    DATETME│
│ created_at    DATETME│           │ updated_at    DATETME│
│ updated_at    DATETME│           └──────────┬───────────┘
└──────────┬───────────┘                      │ 1
           │ 1                                │ N
           │ N                     ┌──────────▼───────────┐
┌──────────▼─────────────┐         │       INVOICES       │
│  MAINTENANCE_RECORDS   │         │──────────────────────│
│────────────────────────│         │ id            BIGINT │ PK
│ id              BIGINT │ PK      │ invoice_#     VARCHAR│ UNIQUE
│ vehicle_id      BIGINT │ FK      │ reservation_id BIGINT│ FK
│ service_date    DATE   │         │ issue_date    DATE   │
│ maintenance_type VARCHR│         │ due_date      DATE   │
│ description     VARCHAR│         │ payment_date  DATE   │
│ cost            DECIMAL│         │ status        VARCHAR│
│ mileage_at_svc  INT    │         │ payment_method VARCHR│
│ next_svc_mileage INT   │         │ subtotal      DECIMAL│
│ next_svc_date   DATE   │         │ tax_rate      DECIMAL│ ← 0.07 IGIC
│ technician_name VARCHAR│         │ tax_amount    DECIMAL│
│ workshop_name   VARCHAR│         │ total         DECIMAL│
│ is_completed    BOOL   │         │ notes         TEXT   │
│ notes           TEXT   │         │ created_at    DATETME│
│ created_at      DATETME│         │ updated_at    DATETME│
└────────────────────────┘         └──────────┬───────────┘
                                              │ 1
                                              │ N
                                   ┌──────────▼───────────┐
                                   │   INVOICE_ITEMS      │
                                   │──────────────────────│
                                   │ id            BIGINT │ PK
                                   │ invoice_id    BIGINT │ FK
                                   │ description   VARCHAR│
                                   │ quantity      DECIMAL│
                                   │ unit_price    DECIMAL│
                                   │ amount        DECIMAL│
                                   └──────────────────────┘''')

h2('5.5 Diagrama de despliegue')

code_block('''┌────────────────────────────────────────────────────────────────────┐
│                       SERVIDOR DE PRODUCCIÓN                       │
│                  Ubuntu Server 24.04 · 4 vCPU · 8 GB               │
│                                                                    │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │                       DOCKER ENGINE                         │  │
│   │                                                             │  │
│   │   ┌──────────────────────┐    ┌──────────────────────┐      │  │
│   │   │  Container: nginx    │    │  Container: db       │      │  │
│   │   │  Image: nginx:1.24   │    │  Image: mysql:8.3    │      │  │
│   │   │  Port: 443 → 80      │    │  Port: 3306 (intern) │      │  │
│   │   └──────────────────────┘    └─────────┬────────────┘      │  │
│   │              │                          │                   │  │
│   │              │ proxy_pass               │                   │  │
│   │              ▼                          │                   │  │
│   │   ┌──────────────────────┐              │                   │  │
│   │   │  Service: spring     │              │                   │  │
│   │   │  systemd unit        │              │                   │  │
│   │   │  java -jar           │              │                   │  │
│   │   │  server-1.0.0.jar    ├──────────────┘                   │  │
│   │   │  Port: 8080          │                                  │  │
│   │   │  JVM: Temurin 21     │                                  │  │
│   │   └──────────────────────┘                                  │  │
│   └─────────────────────────────────────────────────────────────┘  │
│                                                                    │
│   ┌─────────────────────────────────────────────────────────────┐  │
│   │              CRON: backup diario @ 03:00                    │  │
│   │   mysqldump → gzip → gpg encrypt → aws s3 cp → S3 EU-W      │  │
│   └─────────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────────┘''')

h2('5.6 Flujo de la reserva online')

code_block('''                ┌──────────────┐
                │    Cliente   │
                │   /público   │
                └──────┬───────┘
                       │
                       │ Selecciona vehículo + fechas
                       ▼
                ┌──────────────────┐
                │  Datos personales│
                │  + Tarjeta       │
                └──────┬───────────┘
                       │
                       ▼
              ┌─────────────────────┐
              │  Validaciones       │
              │  · Fechas correctas │
              │  · Carnet vigente   │
              │  · Vehículo libre   │
              │  · Tarjeta válida   │
              └────────┬────────────┘
                       │
                  ┌────┴────┐
                  │         │
            FAIL  │         │  OK
                  ▼         ▼
            ┌─────────┐  ┌──────────────────┐
            │ Volver  │  │ CREATE Customer  │ ←── (si no existe)
            │ al form │  │ CREATE Reservation│
            │ con err │  │   status=PENDING │
            └─────────┘  └────────┬─────────┘
                                  │
                                  ▼
                       ┌──────────────────┐
                       │ CREATE Invoice   │
                       │  con líneas IGIC │
                       └────────┬─────────┘
                                │
                                ▼
                       ┌──────────────────┐
                       │ MarkAsPaid       │
                       │ ConfirmReservation│
                       │ +loyalty points  │
                       └────────┬─────────┘
                                │
                                ▼
                       ┌──────────────────┐
                       │ Confirmación al  │
                       │ usuario + email  │
                       └──────────────────┘''')

h2('5.7 Mockups de pantallas principales')

para('Paleta cromática de la aplicación:', bold=True)
table(
    ['Color', 'HEX', 'Uso'],
    [
        ['Azul primario', '#0969DA', 'Botones principales, enlaces, header sidebar'],
        ['Verde éxito',   '#1A7F37', 'Estados positivos (Disponible, Pagada)'],
        ['Amarillo aviso','#9A6700', 'Estados intermedios (Pendiente, Reservado)'],
        ['Rojo error',    '#CF222E', 'Estados negativos (Vencida, Cancelada, Eliminar)'],
        ['Gris neutro',   '#57606A', 'Texto secundario'],
        ['Fondo claro',   '#F6F8FA', 'Fondo general de la app'],
        ['Sidebar oscuro','#161B22', 'Barra lateral de navegación'],
    ],
    col_widths=[3.5, 2.5, 9]
)

para('Pantallas principales (descripción de cada una):', bold=True)
bullet([
    'Login: tarjeta blanca centrada con icono de coche, dos campos (usuario y contraseña) y botón azul "Iniciar sesión". Mensaje de error en banner rojo si las credenciales fallan.',
    'Panel Principal: 8 tarjetas KPI en cuadrícula 4×2 con icono y dato grande. Tabla "Reservas recientes" debajo.',
    'Gestión de Flota: tabla con miniatura del coche, matrícula, modelo, año, categoría, badge coloreado de estado, tarifa y kilometraje. Botones de acción a la derecha (solo visibles para roles con permiso).',
    'Reservas: tabla con número, cliente, vehículo, fechas, días, estado coloreado e importe. Acciones por fila según estado.',
    'Facturación: 4 tarjetas resumen arriba (Ingresos, Pagadas, Vencidas, Total). Tabla de facturas con columnas Subtotal, IGIC, Total.',
    'CRM: vista en dos columnas — listado de clientes + panel detalle con perfil e historial.',
    'Reserva pública: dos columnas — formulario izquierda (recogida, datos, pago) y resumen pegajoso derecha (importe + IGIC + total).',
])

add_page_break()

# ════════════════════════════════════════════════════════════════════════════
# ANEXO: MANUAL DE USUARIO
# ════════════════════════════════════════════════════════════════════════════
h1('Anexo A. Manual de Usuario')

h2('A.1 Acceso al sistema')

para('Aplicación web (cualquier dispositivo):', bold=True)
para('Abre el navegador y entra a https://erp.tuempresa.es. Pulsa "Acceso empleados" arriba a la derecha o entra en /login directamente.', align='justify')

para('Aplicación de escritorio (back-office):', bold=True)
para('Doble clic en el icono de CarFleet ERP en el menú de aplicaciones. Se mostrará la pantalla de login.', align='justify')

para('Credenciales iniciales sembradas (cambiar en la primera sesión):', bold=True)
table(
    ['Rol', 'Usuario', 'Contraseña'],
    [
        ['Administrador', 'admin',    'admin123'],
        ['Gerente',       'gerente',  'gerente123'],
        ['Agente',        'agente',   'agente123'],
        ['Mecánico',      'mecanico', 'mecanico123'],
    ],
    col_widths=[5, 5, 5]
)

h2('A.2 Manual del rol AGENTE DE MOSTRADOR')

para('Crear una reserva en mostrador:', bold=True)
numbered([
    'En el menú lateral pulsa Reservas.',
    'Pulsa el botón "+ Nueva Reserva".',
    'Selecciona el cliente; si es nuevo, créalo antes desde el módulo Clientes.',
    'Selecciona el vehículo del desplegable.',
    'Indica fechas de recogida y devolución.',
    'Indica lugar de recogida y devolución.',
    'Si aplica, añade cargos extra o descuentos.',
    'Pulsa Guardar. La reserva quedará en estado Pendiente.',
    'Pulsa Confirmar para pasarla a Confirmada.',
])

para('Recogida del vehículo (check-out):', bold=True)
numbered([
    'Busca la reserva en la lista.',
    'Verifica los datos con el cliente.',
    'Pulsa Activar. El vehículo se marca como Alquilado.',
])

para('Devolución del vehículo (check-in):', bold=True)
numbered([
    'Localiza la reserva activa.',
    'Pulsa Completar.',
    'Introduce el kilometraje final.',
    'La reserva pasa a Completada y el vehículo a Disponible.',
])

h2('A.3 Manual del rol GERENTE')

para(
    'Como gerente tienes acceso a todos los módulos del negocio excepto a la '
    'gestión de usuarios. Tu rol principal es supervisar la operativa, '
    'gestionar la flota y la facturación.', align='justify')

bullet([
    'Panel: KPIs en tiempo real.',
    'Flota: alta, edición y eliminación de vehículos. La eliminación requiere que no haya reservas asociadas activas o futuras.',
    'Facturación: generación desde reservas (la reserva debe estar Activa o Completada), envío, marcado como pagada y cancelación. Por exigencia legal, las facturas no se eliminan, solo se cancelan.',
    'Mantenimiento: consulta del histórico completo por vehículo con coste acumulado.',
    'CRM: edición y eliminación de clientes (con anonimización en caso de tener facturas históricas, por obligación fiscal).',
])

h2('A.4 Manual del rol MECÁNICO')

para(
    'Al entrar ves únicamente Panel, Flota (solo lectura) y Mantenimiento.',
    align='justify')

para('Añadir un registro de mantenimiento:', bold=True)
numbered([
    'Menú Mantenimiento.',
    'Pulsa "+ Añadir Registro".',
    'Selecciona el vehículo y el tipo de intervención (Cambio de aceite, Frenos, ITV, etc.).',
    'Introduce fecha, descripción, coste y kilometraje del vehículo en el momento del servicio.',
    'Opcionalmente, indica el kilometraje o fecha del próximo servicio.',
    'Indica tu nombre como técnico.',
    'Marca "Realizado" si ya has terminado.',
    'Pulsa Guardar.',
])

h2('A.5 Manual del rol ADMINISTRADOR')

para('Crear un nuevo usuario:', bold=True)
numbered([
    'Menú Usuarios.',
    'Pulsa "+ Nuevo Usuario".',
    'Introduce nombre de usuario (login), nombre completo, email y rol.',
    'Establece una contraseña inicial (mínimo 6 caracteres).',
    'Pulsa Guardar y comunica las credenciales al usuario.',
])

para('Otras acciones disponibles:', bold=True)
bullet([
    'Cambiar contraseña de un usuario.',
    'Activar/Desactivar una cuenta (útil para bajas temporales sin perder histórico).',
    'Eliminar una cuenta (solo si el empleado deja la empresa). No puedes eliminarte a ti mismo.',
])

h2('A.6 Manual del cliente público (reserva online)')

numbered([
    'Entra en https://erp.tuempresa.es/public/.',
    'Pulsa "Ver disponibilidad" o navega al "Catálogo".',
    'Indica fechas y opcionalmente categoría. Pulsa Buscar.',
    'Selecciona un vehículo y pulsa Reservar.',
    'Rellena tus datos personales y los del carnet de conducir.',
    'Selecciona puntos de recogida y devolución.',
    'Introduce los datos de la tarjeta de crédito.',
    'Acepta las condiciones y la política de privacidad.',
    'Pulsa "Pagar y reservar". Recibirás email de confirmación con tu número de reserva.',
])

h2('A.7 Resolución de problemas comunes')

table(
    ['Problema', 'Solución'],
    [
        ['"Usuario o contraseña incorrectos"', 'Verifica mayúsculas. Pide al administrador que te resetee la contraseña.'],
        ['"No puedo eliminar este vehículo"', 'Tiene reservas asociadas. Márcalo como "Fuera de Servicio" en su lugar.'],
        ['"No puedo eliminar esta factura"', 'Las facturas no se eliminan por ley. Cancélala.'],
        ['"El carnet caduca durante el alquiler"', 'El sistema lo detecta automáticamente. Pide carnet vigente o ajusta fechas.'],
        ['"La web no carga desde el móvil"', 'Verifica que estás en la red Wi-Fi corporativa o con VPN.'],
        ['"Olvidé mi contraseña"', 'Solo el administrador puede restablecerla.'],
    ],
    col_widths=[6, 9]
)

# ── Cierre ────────────────────────────────────────────────────────────────────
add_page_break()
h1('Fin del documento')
para('CarFleet ERP — Sistema de Gestión Integral para Empresa de Alquiler de Vehículos sin Conductor', italic=True, align='center')
para('Documento elaborado por Kiara Maldonado · Mayo de 2026', italic=True, align='center', color=GREY)


# ── Guardar ───────────────────────────────────────────────────────────────────
out = '/Users/kiarota/car-rental-erp/docs/CarFleet-ERP-Documentacion.docx'
doc.save(out)
print(f'OK → {out}')

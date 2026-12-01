-- =====================================================================
-- REY-VEN · Sistema de gestión de pedidos
-- Modelo físico (MySQL 8). 14 tablas, derivado del modelo lógico (APF2).
-- Compatible con H2 en modo MySQL para la ejecución de demostración.
-- =====================================================================

CREATE TABLE IF NOT EXISTS rol (
  id_rol        INT AUTO_INCREMENT PRIMARY KEY,
  nombre        VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS usuario (
  id_usuario      INT AUTO_INCREMENT PRIMARY KEY,
  id_rol          INT          NOT NULL,
  nombres         VARCHAR(60)  NOT NULL,
  apellidos       VARCHAR(60)  NOT NULL,
  nombre_usuario  VARCHAR(30)  NOT NULL UNIQUE,
  clave_hash      VARCHAR(100) NOT NULL,
  activo          BOOLEAN      NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES rol (id_rol)
);

CREATE TABLE IF NOT EXISTS categoria (
  id_categoria  INT AUTO_INCREMENT PRIMARY KEY,
  nombre        VARCHAR(40) NOT NULL UNIQUE,
  orden         INT         NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS producto (
  id_producto   INT AUTO_INCREMENT PRIMARY KEY,
  id_categoria  INT           NOT NULL,
  nombre        VARCHAR(80)   NOT NULL,
  descripcion   VARCHAR(255),
  precio        DECIMAL(8,2)  NOT NULL,
  disponible    BOOLEAN       NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria),
  CONSTRAINT ck_producto_precio CHECK (precio > 0)
);

CREATE TABLE IF NOT EXISTS complemento (
  id_complemento INT AUTO_INCREMENT PRIMARY KEY,
  nombre         VARCHAR(40) NOT NULL,
  tipo           VARCHAR(15) NOT NULL,
  CONSTRAINT ck_complemento_tipo CHECK (tipo IN ('CREMA', 'ACOMPANAMIENTO'))
);

CREATE TABLE IF NOT EXISTS plataforma_delivery (
  id_plataforma INT AUTO_INCREMENT PRIMARY KEY,
  nombre        VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS pedido (
  id_pedido      INT AUTO_INCREMENT PRIMARY KEY,
  numero_pedido  VARCHAR(12)   NOT NULL UNIQUE,
  id_usuario     INT           NOT NULL,
  id_plataforma  INT           NULL,
  canal          VARCHAR(10)   NOT NULL,
  referencia     VARCHAR(60)   NOT NULL,
  codigo_externo VARCHAR(40)   NULL,
  estado         VARCHAR(15)   NOT NULL,
  observacion    VARCHAR(255)  NULL,
  fecha_hora     DATETIME      NOT NULL,
  total          DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_pedido_usuario    FOREIGN KEY (id_usuario)    REFERENCES usuario (id_usuario),
  CONSTRAINT fk_pedido_plataforma FOREIGN KEY (id_plataforma) REFERENCES plataforma_delivery (id_plataforma),
  CONSTRAINT ck_pedido_canal  CHECK (canal IN ('LOCAL', 'DELIVERY')),
  CONSTRAINT ck_pedido_estado CHECK (estado IN ('REGISTRADO','EN_PREPARACION','LISTO','ENTREGADO','CANCELADO'))
);

CREATE TABLE IF NOT EXISTS detalle_pedido (
  id_detalle      INT AUTO_INCREMENT PRIMARY KEY,
  id_pedido       INT           NOT NULL,
  id_producto     INT           NOT NULL,
  cantidad        INT           NOT NULL,
  precio_unitario DECIMAL(8,2)  NOT NULL,
  subtotal        DECIMAL(10,2) NOT NULL,
  nota            VARCHAR(255)  NULL,
  CONSTRAINT fk_detalle_pedido   FOREIGN KEY (id_pedido)   REFERENCES pedido (id_pedido) ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto),
  CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0)
);

CREATE TABLE IF NOT EXISTS detalle_complemento (
  id_detalle     INT NOT NULL,
  id_complemento INT NOT NULL,
  PRIMARY KEY (id_detalle, id_complemento),
  CONSTRAINT fk_dc_detalle     FOREIGN KEY (id_detalle)     REFERENCES detalle_pedido (id_detalle) ON DELETE CASCADE,
  CONSTRAINT fk_dc_complemento FOREIGN KEY (id_complemento) REFERENCES complemento (id_complemento)
);

CREATE TABLE IF NOT EXISTS historial_estado (
  id_historial INT AUTO_INCREMENT PRIMARY KEY,
  id_pedido    INT         NOT NULL,
  id_usuario   INT         NOT NULL,
  estado       VARCHAR(15) NOT NULL,
  fecha_hora   DATETIME    NOT NULL,
  CONSTRAINT fk_historial_pedido  FOREIGN KEY (id_pedido)  REFERENCES pedido (id_pedido) ON DELETE CASCADE,
  CONSTRAINT fk_historial_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
);

CREATE TABLE IF NOT EXISTS medio_pago (
  id_medio_pago INT AUTO_INCREMENT PRIMARY KEY,
  nombre        VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS pago (
  id_pago        INT AUTO_INCREMENT PRIMARY KEY,
  id_pedido      INT           NOT NULL UNIQUE,
  id_medio_pago  INT           NOT NULL,
  id_usuario     INT           NOT NULL,
  monto          DECIMAL(10,2) NOT NULL,
  monto_recibido DECIMAL(10,2) NULL,
  fecha_hora     DATETIME      NOT NULL,
  CONSTRAINT fk_pago_pedido  FOREIGN KEY (id_pedido)     REFERENCES pedido (id_pedido),
  CONSTRAINT fk_pago_medio   FOREIGN KEY (id_medio_pago) REFERENCES medio_pago (id_medio_pago),
  CONSTRAINT fk_pago_usuario FOREIGN KEY (id_usuario)    REFERENCES usuario (id_usuario)
);

CREATE TABLE IF NOT EXISTS comprobante (
  id_comprobante INT AUTO_INCREMENT PRIMARY KEY,
  id_pago        INT         NOT NULL UNIQUE,
  tipo           VARCHAR(20) NOT NULL,
  serie          VARCHAR(4)  NOT NULL,
  numero         VARCHAR(8)  NOT NULL,
  fecha_emision  DATE        NOT NULL,
  CONSTRAINT fk_comprobante_pago FOREIGN KEY (id_pago) REFERENCES pago (id_pago),
  CONSTRAINT uq_comprobante UNIQUE (serie, numero)
);

CREATE TABLE IF NOT EXISTS arqueo_caja (
  id_arqueo      INT AUTO_INCREMENT PRIMARY KEY,
  id_usuario     INT           NOT NULL,
  fecha_jornada  DATE          NOT NULL UNIQUE,
  monto_sistema  DECIMAL(10,2) NOT NULL,
  monto_contado  DECIMAL(10,2) NOT NULL,
  diferencia     DECIMAL(10,2) NOT NULL,
  observacion    VARCHAR(255)  NULL,
  CONSTRAINT fk_arqueo_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
);

CREATE INDEX ix_pedido_estado ON pedido (estado);
CREATE INDEX ix_pedido_fecha  ON pedido (fecha_hora);
CREATE INDEX ix_historial_pedido ON historial_estado (id_pedido);

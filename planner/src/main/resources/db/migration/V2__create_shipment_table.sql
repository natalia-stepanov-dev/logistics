CREATE TABLE shipment.shipment (
                                   id              BIGINT IDENTITY NOT NULL,
                                   shipment_number NVARCHAR(12)    NOT NULL,
                                   external_ref    NVARCHAR(50)    COLLATE Latin1_General_100_BIN2 NOT NULL,
                                   source_channel  NVARCHAR(10)    NOT NULL,
                                   sender_name     NVARCHAR(100)   NOT NULL,
                                   recipient_name  NVARCHAR(100)   NOT NULL,
                                   street          NVARCHAR(100)   NOT NULL,
                                   zip             NVARCHAR(5)     NOT NULL,
                                   city            NVARCHAR(100)   NOT NULL,
                                   loading_meters  DECIMAL(5, 2)   NOT NULL,
                                   weight_kg       INT             NOT NULL,
                                   product         NVARCHAR(20)    NOT NULL,
                                   status          NVARCHAR(20)    NOT NULL,
                                   status_seq      INT             NOT NULL,
                                   delivery_date   DATE            NULL,
                                   failure_reason  NVARCHAR(200)   NULL,
                                   version         BIGINT          NOT NULL,
                                   created_at      DATETIMEOFFSET  NOT NULL,
                                   updated_at      DATETIMEOFFSET  NOT NULL,
                                   CONSTRAINT pk_shipment PRIMARY KEY (id),
                                   CONSTRAINT uq_shipment_shipment_number UNIQUE (shipment_number),
                                   CONSTRAINT uq_shipment_source_channel_external_ref UNIQUE (source_channel, external_ref)
);

CREATE SEQUENCE shipment.shipment_number_seq AS BIGINT
    START WITH 1
    MAXVALUE 9999999999
    NO CYCLE;

CREATE TABLE tracking.tracking_event (
                                         id              BIGINT IDENTITY NOT NULL,
                                         shipment_number NVARCHAR(12)    NOT NULL,
                                         zip             NVARCHAR(5)     NOT NULL,
                                         status          NVARCHAR(20)    NOT NULL,
                                         status_seq      INT             NOT NULL,
                                         occurred_at     DATETIMEOFFSET  NOT NULL,
                                         CONSTRAINT pk_tracking_event PRIMARY KEY (id),
                                         CONSTRAINT uq_tracking_event_shipment_number_status_seq UNIQUE (shipment_number, status_seq)
);

-- liquibase formatted sql
-- changeset mydashboard-identity:update_db_mydashboard_identity-1.0.2-1.0.3.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM core_datastore WHERE entity_key='module.mydashboard.identity.site_property.mobileCertifier.checkbox'
INSERT INTO core_datastore ( entity_key, entity_value ) VALUES ( 'module.mydashboard.identity.site_property.mobileCertifier.checkbox', '1' );
-- changeset mydashboard-identity:update_db_mydashboard_identity-1.0.2-1.0.3.sql-2
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM core_datastore WHERE entity_key='module.mydashboard.identity.site_property.franceconnectCertifier.checkbox'
INSERT INTO core_datastore ( entity_key, entity_value ) VALUES ( 'module.mydashboard.identity.site_property.franceconnectCertifier.checkbox', '1' );

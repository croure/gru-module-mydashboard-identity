-- liquibase formatted sql
-- changeset mydashboard-identity:init_core_identitystore.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM core_datastore WHERE entity_key='module.mydashboard.identity.site_property.mobileCertifier.checkbox'
INSERT INTO core_datastore ( entity_key, entity_value ) VALUES ( 'module.mydashboard.identity.site_property.mobileCertifier.checkbox', '1' );
-- changeset mydashboard-identity:init_core_identitystore.sql-2
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM core_datastore WHERE entity_key='module.mydashboard.identity.site_property.franceconnectCertifier.checkbox'
INSERT INTO core_datastore ( entity_key, entity_value ) VALUES ( 'module.mydashboard.identity.site_property.franceconnectCertifier.checkbox', '1' );

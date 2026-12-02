/*
 * Copyright (c) 2002-2026, Mairie de Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.mydashboard.modules.identity.service;

import java.util.Optional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import fr.paris.lutece.plugins.identityquality.v3.web.rs.service.IdentityQualityTransportRest;
import fr.paris.lutece.plugins.identityquality.v3.web.service.IIdentityQualityTransportProvider;
import fr.paris.lutece.plugins.identityquality.v3.web.service.IdentityQualityService;
import fr.paris.lutece.plugins.identitystore.v3.business.IHttpTransportProvider;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.service.HttpAccessTransport;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.service.HttpApiManagerAccessTransport;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.service.IdentityTransportRest;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.service.ServiceContractTransportRest;
import fr.paris.lutece.plugins.identitystore.v3.web.service.IIdentityTransportProvider;
import fr.paris.lutece.plugins.identitystore.v3.web.service.IServiceContractTransportProvider;
import fr.paris.lutece.plugins.identitystore.v3.web.service.IdentityService;
import fr.paris.lutece.plugins.identitystore.v3.web.service.ServiceContractService;
import fr.paris.lutece.portal.service.site.properties.ILocalizedSitePropertiesGroup;
import fr.paris.lutece.portal.service.site.properties.SitePropertiesGroup;
import fr.paris.lutece.portal.service.util.CdiHelper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Produces the beans that the Spring context mydashboard-identity_context.xml declared in v7, with the same names (one
 * exception, see {@link #BEAN_IDENTITY_QUALITY_TRANSPORT}), configured by the mydashboard.identity.* properties. Other
 * plugins (fccertifier, attachment-request, myluteceuser-gu) use the identity store beans by name. A reference to
 * another bean is a bean name read from the configuration.
 */
@ApplicationScoped
public class MyDashboardIdentityBeansProducer
{
    @Inject
    private Instance<IHttpTransportProvider> _httpTransports;

    @Inject
    private Instance<IIdentityTransportProvider> _identityTransports;

    @Inject
    private Instance<IServiceContractTransportProvider> _serviceContractTransports;

    @Inject
    private Instance<IIdentityQualityTransportProvider> _identityQualityTransports;

    public static final String BEAN_IDENTITYSTORE_TRANSPORT = "mydashboard-identity.identitystore.httpAccessTransport";
    public static final String BEAN_IDENTITY_TRANSPORT_REST = "mydashboard-identity.identity.httpAccess";
    public static final String BEAN_IDENTITYSTORE_SERVICE = "mydashboard-identity.identitystore.service";
    public static final String BEAN_SERVICE_CONTRACT_TRANSPORT_REST = "mydashboard-identity.serviceContract.httpAccess";
    public static final String BEAN_SERVICE_CONTRACT_SERVICE = "mydashboard-identity.serviceContract.service";
    /**
     * v7 name: mydashboard-identity.identityQualityService.httpTransport. CDI refuses a bean name that is a prefix of
     * another one (mydashboard-identity.identityQualityService), so the transport is renamed.
     */
    public static final String BEAN_IDENTITY_QUALITY_TRANSPORT = "mydashboard-identity.identityQuality.httpTransport";
    public static final String BEAN_IDENTITY_QUALITY_TRANSPORT_REST = "mydashboard-identity.identityQualityTransportRest";
    public static final String BEAN_IDENTITY_QUALITY_SERVICE = "mydashboard-identity.identityQualityService";
    public static final String BEAN_SITE_PROPERTIES_GROUP = "mydashboard-identity.sitePropertiesGroup";

    /**
     * Produces the HTTP transport to the identity store: direct, or through the API manager (Gravitee) when
     * mydashboard.identity.identitystore.apiManager is true.
     *
     * @param bApiManager
     *            true to go through the API manager
     * @param apiEndPointUrl
     *            the end point of the identity store API
     * @param accessManagerEndPointUrl
     *            the token end point of the API manager
     * @param accessManagerCredentials
     *            the credentials of the API manager
     * @return the transport
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_IDENTITYSTORE_TRANSPORT )
    public IHttpTransportProvider produceIdentityStoreTransport(
            @ConfigProperty( name = "mydashboard.identity.identitystore.apiManager", defaultValue = "false" ) boolean bApiManager,
            @ConfigProperty( name = "mydashboard.identity.identitystore.ApiEndPointUrl" ) Optional<String> apiEndPointUrl,
            @ConfigProperty( name = "mydashboard.identity.identitystore.AccessManagerEndPointUrl" ) Optional<String> accessManagerEndPointUrl,
            @ConfigProperty( name = "mydashboard.identity.identitystore.AccessManagerCredential" ) Optional<String> accessManagerCredentials )
    {
        if ( bApiManager )
        {
            HttpApiManagerAccessTransport transport = new HttpApiManagerAccessTransport( );
            apiEndPointUrl.ifPresent( transport::setApiEndPointUrl );
            accessManagerEndPointUrl.ifPresent( transport::setAccessManagerEndPointUrl );
            accessManagerCredentials.ifPresent( transport::setAccessManagerCredentials );
            return transport;
        }

        HttpAccessTransport transport = new HttpAccessTransport( );
        apiEndPointUrl.ifPresent( transport::setApiEndPointUrl );
        return transport;
    }

    /**
     * Produces the REST transport of the identity store.
     *
     * @param transport
     *            the name of the HTTP transport bean
     * @return the REST transport
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_IDENTITY_TRANSPORT_REST )
    public IIdentityTransportProvider produceIdentityTransportRest(
            @ConfigProperty( name = "mydashboard.identity.identity.httpAccess.transport" ) Optional<String> transport )
    {
        return new IdentityTransportRest( CdiHelper.resolve( _httpTransports, transport.orElse( BEAN_IDENTITYSTORE_TRANSPORT ) ) );
    }

    /**
     * Produces the identity store service.
     *
     * @param transport
     *            the name of the REST transport bean
     * @return the service
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_IDENTITYSTORE_SERVICE )
    public IdentityService produceIdentityService( @ConfigProperty( name = "mydashboard.identity.identitystore.service.transport" ) Optional<String> transport )
    {
        return new IdentityService( CdiHelper.resolve( _identityTransports, transport.orElse( BEAN_IDENTITY_TRANSPORT_REST ) ) );
    }

    /**
     * Produces the REST transport of the service contracts.
     *
     * @param transport
     *            the name of the HTTP transport bean
     * @return the REST transport
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_SERVICE_CONTRACT_TRANSPORT_REST )
    public IServiceContractTransportProvider produceServiceContractTransportRest(
            @ConfigProperty( name = "mydashboard.identity.serviceContract.httpAccess.transport" ) Optional<String> transport )
    {
        return new ServiceContractTransportRest( CdiHelper.resolve( _httpTransports, transport.orElse( BEAN_IDENTITYSTORE_TRANSPORT ) ) );
    }

    /**
     * Produces the service contract service.
     *
     * @param transport
     *            the name of the REST transport bean
     * @return the service
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_SERVICE_CONTRACT_SERVICE )
    public ServiceContractService produceServiceContractService(
            @ConfigProperty( name = "mydashboard.identity.serviceContract.service.transport" ) Optional<String> transport )
    {
        return new ServiceContractService( CdiHelper.resolve( _serviceContractTransports,
                transport.orElse( BEAN_SERVICE_CONTRACT_TRANSPORT_REST ) ) );
    }

    /**
     * Produces the HTTP transport to the identity quality API, through the API manager.
     *
     * @param apiEndPointUrl
     *            the end point of the API
     * @param accessManagerEndPointUrl
     *            the token end point of the API manager
     * @param accessManagerCredentials
     *            the credentials of the API manager
     * @return the transport
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_IDENTITY_QUALITY_TRANSPORT )
    public IHttpTransportProvider produceIdentityQualityTransport(
            @ConfigProperty( name = "mydashboard.identity.identitystore.ApiEndPointUrl" ) Optional<String> apiEndPointUrl,
            @ConfigProperty( name = "mydashboard.identity.identitystore.AccessManagerEndPointUrl" ) Optional<String> accessManagerEndPointUrl,
            @ConfigProperty( name = "mydashboard.identity.identitystore.AccessManagerCredential" ) Optional<String> accessManagerCredentials )
    {
        fr.paris.lutece.plugins.identityquality.v3.web.rs.service.HttpApiManagerAccessTransport transport = new fr.paris.lutece.plugins.identityquality.v3.web.rs.service.HttpApiManagerAccessTransport( );
        apiEndPointUrl.ifPresent( transport::setApiEndPointUrl );
        accessManagerEndPointUrl.ifPresent( transport::setAccessManagerEndPointUrl );
        accessManagerCredentials.ifPresent( transport::setAccessManagerCredentials );
        return transport;
    }

    /**
     * Produces the REST transport of the identity quality API.
     *
     * @param transport
     *            the name of the HTTP transport bean
     * @return the REST transport
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_IDENTITY_QUALITY_TRANSPORT_REST )
    public IIdentityQualityTransportProvider produceIdentityQualityTransportRest(
            @ConfigProperty( name = "mydashboard.identity.identityQualityTransportRest.transport" ) Optional<String> transport )
    {
        return new IdentityQualityTransportRest( CdiHelper.resolve( _httpTransports, transport.orElse( BEAN_IDENTITY_QUALITY_TRANSPORT ) ) );
    }

    /**
     * Produces the identity quality service.
     *
     * @param transport
     *            the name of the REST transport bean
     * @return the service
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_IDENTITY_QUALITY_SERVICE )
    public IdentityQualityService produceIdentityQualityService(
            @ConfigProperty( name = "mydashboard.identity.identityQualityService.transport" ) Optional<String> transport )
    {
        return new IdentityQualityService( CdiHelper.resolve( _identityQualityTransports,
                transport.orElse( BEAN_IDENTITY_QUALITY_TRANSPORT_REST ) ) );
    }

    /**
     * Produces the group of site properties of the module (certifiers shown on the dashboard).
     *
     * @return the group
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_SITE_PROPERTIES_GROUP )
    public ILocalizedSitePropertiesGroup produceSitePropertiesGroup( )
    {
        SitePropertiesGroup group = new SitePropertiesGroup( );
        group.setNameKey( "module.mydashboard.identity.site_properties.name" );
        group.setDescriptionKey( "module.mydashboard.identity.site_properties.description" );
        group.setKeysPrefix( "module.mydashboard.identity.site_property." );
        return group;
    }
}

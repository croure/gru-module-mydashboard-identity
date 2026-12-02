/*
 * Copyright (c) 2002-2016, Mairie de Paris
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
package fr.paris.lutece.plugins.mydashboard.modules.identity.web;

import java.util.Arrays;
import java.util.Map;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;

import fr.paris.lutece.plugins.avatar.service.AvatarService;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.IdentityDto;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.contract.ServiceContractSearchResponse;
import fr.paris.lutece.plugins.identitystore.v3.web.service.IdentityService;
import fr.paris.lutece.plugins.mydashboard.modules.identity.business.DashboardIdentity;
import fr.paris.lutece.plugins.mydashboard.modules.identity.service.IDashBoardIdentityService;
import fr.paris.lutece.plugins.mydashboard.modules.identity.service.MyDashboardIdentityBeansProducer;
import fr.paris.lutece.plugins.mydashboard.modules.identity.util.Constants;
import fr.paris.lutece.plugins.mydashboard.modules.identity.util.DashboardIdentityUtils;
import fr.paris.lutece.plugins.verifybackurl.service.AuthorizedUrlService;
import fr.paris.lutece.portal.service.admin.AccessDeniedException;
import fr.paris.lutece.portal.service.datastore.DatastoreService;
import fr.paris.lutece.portal.service.i18n.I18nService;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.SecurityService;
import fr.paris.lutece.portal.service.security.UserNotSignedException;
import fr.paris.lutece.portal.service.site.properties.ILocalizedSitePropertiesGroup;
import fr.paris.lutece.portal.web.cdi.mvc.Models;
import fr.paris.lutece.portal.service.util.AppException;
import fr.paris.lutece.portal.service.util.AppLogService;
import fr.paris.lutece.portal.service.util.AppPathService;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.portal.util.mvc.xpage.MVCApplication;
import fr.paris.lutece.portal.util.mvc.xpage.annotations.Controller;
import fr.paris.lutece.portal.web.xpages.XPage;
import fr.paris.lutece.util.ReferenceItem;
import fr.paris.lutece.util.ReferenceList;

/**
 * MyDashboardIdentity application
 */
@SessionScoped
@Named( "mydashboard-identity.xpage.mydashboardIdentity" )
@Controller( xpageName = "mydashboardIdentity", pageTitleI18nKey = "module.mydashboard.identity.xpage.getIdentity.pageTitle", pagePathI18nKey = "module.mydashboard.identity.xpage.getIdentity.pagePath", securityTokenEnabled = true )
public class IdentityXPage extends MVCApplication
{
    private static final long   serialVersionUID                          = 1L;
    private static final String VIEW_GET_VIEW_IDENTITY                    = "getViewIdentity";
    private static final String VIEW_GET_MODIFY_IDENTITY                  = "getModifyIdentity";
    private static final String VIEW_GET_CHECK_IDENTITY                   = "getCheckIdentity";

    private static final String ACTION_DO_MODIFY_IDENTITY                 = "doModifyIdentity";
    private static final String ACTION_DO_CHECK_IDENTITY                  = "doCheckIdentity";
    private static final String ACTION_DO_COMPLETE_SUSPICIOUS_IDENTITY    = "doCompleteIdentity";

    private static final String PARAMETER_BACK                            = "back";
    private static final String PARAMETER_APP_CODE                        = "app_code";
    private static final String PARAMETER_ORIGIN_ACTION                   = "origin";

    private static final String MARK_IDENTITY                             = "identity";
    private static final String MARK_VIEW_MODE                            = "viewMode";
    private static final String MARK_AVATAR_URL                           = "avatar_url";
    private static final String MARK_AVATARSERVER_POST_URL                = "avatarserver_post_url";
    private static final String MARK_MYDASHBOARD_SITE_PROPERTIES          = "mydashboard_site_properties";
    private static final String BEAN_MYDASHBOARD_IDENTITY_SITE_PROPERTIES = "mydashboard-identity.sitePropertiesGroup";
    private static final String MARK_SERVICE_URL                          = "service_url";
    private static final String MARK_SERVICE_NAME                         = "service_name";
    private static final String MARK_MANDATORY_INFORMATIONS_SAVED         = "mandatory_informations_saved";
    private static final String MARK_NEED_CERTIFICATION_FC                = "needCertificationFC";
    private static final String MARK_NEED_LOGIN_CERTIFICATION             = "needLoginCertification";
    private static final String MARK_NEED_EMAIL_CERTIFICATION             = "needEmailCertification";
    private static final String MARK_NEED_ATTACHMENT_CERTIFICATION        = "needAttachmentCertification";

    private static final String TEMPLATE_GET_VIEW_MODIFY_IDENTITY         = "skin/plugins/mydashboard/modules/identity/edit_identity.html";
    private static final String TEMPLATE_GET_VIEW_CHECK_IDENTITY          = "skin/plugins/mydashboard/modules/identity/check_identity.html";
    private static final String TEMPLATE_SUSPICIOUS_COMPLETE_IDENTITY     = "skin/plugins/mydashboard/modules/identity/suspiciousIdentity/view_complete_identity.html";
    private static final String TEMPLATE_GET_VIEW_ERROR                   = "skin/plugins/mydashboard/modules/identity/view_error.html";

    private static final String MARK_GENDER_LIST                          = "genderlist";
    private static final String MARK_CONTACT_MODE_LIST                    = "contact_modeList";
    private static final String MARK_ORIGIN_ACTION                        = "origin";
    private static final String MARK_NS_NAME                              = "numericServiceName";
    private static final String MARK_APP_CODE                             = "appCode";
    private static final String MARK_ERROR_CODE          				  = "errorCode";
  
    private static final String BEAN_IDENTITYSTORE_SERVICE                = "mydashboard-identity.identitystore.service";
    private static final String SPLIT_PATTERN                             = ";";
    private static final String PROPERTY_AVATERSERVER_POST_URL            = "mydashboard.identity.avatarserver.post.url";
    @Inject
    @ConfigProperty( name = PROPERTY_AVATERSERVER_POST_URL )
    private String AVATARSERVER_POST_URL;

    private static final String ROLE_MYDASHBOARD_CS_REQUIREMENTS_FULLFILLED    = "mydashboard.identity.roleMydashboardCsRequirementsFullFilled";
    private static final String APP_CODE_SERVICE_CONTRACT_MON_PARIS            = "mydashboard.identity.appCodeServiceContractMonParis";
    private static final String ERROR_SERVICE_CONTRACT_NOT_FOUND 		  = "SERVICE_CONTRACT_NOT_FOUND";
    
    // Views
    private static final String VIEW_VALIDATE_LAST_NAME                   = "validate_lastName";
    private static final String VIEW_VALIDATE_PREFERRED_USERNAME          = "validate_preferredUsername";
    private static final String VIEW_VALIDATE_FISRTNAME                   = "validate_firstname";
    private static final String VIEW_VALIDATE_BIRTHDATE                   = "validate_birthdate";
    private static final String VIEW_VALIDATE_BIRTHPLACE                  = "validate_birthplace";
    private static final String VIEW_VALIDATE_BIRTHCOUNTRY                = "validate_birthcountry";
    private static final String VIEW_VALIDATE_ADDRESS                     = "validate_address";
    private static final String VIEW_VALIDATE_ADDRESS_DETAIL              = "validate_addressdetail";
    private static final String VIEW_VALIDATE_ADDRESS_POSTALCODE          = "validate_addressPostalcode";
    private static final String VIEW_VALIDATE_ADDRESS_CITY                = "validate_addressCity";
    private static final String VIEW_VALIDATE_EMAIL                       = "validate_email";
    private static final String VIEW_VALIDATE_PHONE                       = "validate_phone";
    private static final String VIEW_VALIDATE_MOBILEPHONE                 = "validate_mobilephone";
    private static final String VIEW_SUSPICION_IDENTITY_COMPLETION        = "completeIdentity";
    
    //PROPERTIES
    @Inject
    @ConfigProperty( name = "mydashboard.identity.suspicious.modify_account.redirect.page" )
    private String PROPERTY_REDIRECT_MODIFY_ACCOUNT_PAGE;
    @Inject
    @ConfigProperty( name = "mydashboard.identity.suspicious.modify_account.redirect.view" )
    private String PROPERTY_REDIRECT_MODIFY_ACCOUNT_VIEW;
    @Inject
    @ConfigProperty( name = "mydashboard.identity.suspicious.completion_account.redirect.view" )
    private String PROPERTY_REDIRECT_COMPLETION_ACCOUNT_VIEW;
    @Inject
    @ConfigProperty( name = "mydashboard.identity.completion_attributes_need_certification" )
    private String PROPERTY_COMPLETION_ATTRIBUTES_NEED_FC;
    @Inject
    @ConfigProperty( name = "myluteceusergu.identitystore.emailcertifier.code", defaultValue = "emailcertifier" )
    private String PROPERTY_IDENTITYSTORE_EMAIL_CERTIFIER_CODE;
    @Inject
    @ConfigProperty( name = "myluteceusergu.identitystore.fccertifier.code", defaultValue = "fccertifier" )
    private String PROPERTY_FC_CERTIFIER_CODE;
    @Inject
    @ConfigProperty( name = "mydashboard.identity.completion.certify_email" )
    private String PROPERTY_REDIRECT_URL_CERTIFY_EMAIL;
    @Inject
    @ConfigProperty( name = "mydashboard.identity.emailcertifier.level_min", defaultValue = "200" )
    private int PROPERTY_IDENTITYSTORE_EMAIL_LEVEL_MIN;
    @Inject
    @ConfigProperty( name = "mydashboard.identity.suspicious.list_attributes.to_check" )
    private String PROPERTY_LIST_ATTRIBUTES_TO_CHECK;
    @Inject
    @ConfigProperty( name = "mydashboard.identity.certification_pj.level_min", defaultValue = "100" )
    private int PROPERTY_CERTIFICATION_PJ_LEVEL_MIN;
    @Inject
    @ConfigProperty( name = "mydashboard.identity.certification_pj.level_max", defaultValue = "400" )
    private int PROPERTY_CERTIFICATION_PJ_LEVEL_MAX;
    
    private ReferenceList       _lstContactModeList;
    private ReferenceList       _lstGenderList;

    // session variable
    private DashboardIdentity   _dashboardIdentity;
    private DashboardIdentity   _checkdIdentity;
    private DashboardIdentity   _completionIdentity;
    private String              _strAppCode;
    private boolean             _bMandatoryInformationsSaved;

    private boolean             _bReInitAppCode                           = false;
    private String              _originActionCompletion;

    @Inject
    @ConfigProperty( name = APP_CODE_SERVICE_CONTRACT_MON_PARIS )
    private String _strAppCodeMonParis;

    @Inject
    @ConfigProperty( name = ROLE_MYDASHBOARD_CS_REQUIREMENTS_FULLFILLED )
    private String _strRoleCsRequirementsFullFilled;

    @Inject
    private Models _models;

    @Inject
    private AuthorizedUrlService _authorizedUrlService;

    @Inject
    private IDashBoardIdentityService _dashboardIdentityService;

    @Inject
    private DashboardIdentityUtils _dashboardIdentityUtils;

    @Inject
    @Named( MyDashboardIdentityBeansProducer.BEAN_SITE_PROPERTIES_GROUP )
    private ILocalizedSitePropertiesGroup _dashboardPropertiesGroup;

    /**
     * Builds the reference lists (not in the constructor: CDI also calls it for the client proxy)
     */
    @PostConstruct
    void init( )
    {
        _lstGenderList = new ReferenceList( );

        int i = 0;

        for ( String sItem : Constants.PROPERTY_KEY_GENDER_LIST.split( SPLIT_PATTERN ) )
        {
            ReferenceItem refItm = new ReferenceItem( );
            refItm.setName( sItem );
            refItm.setCode( String.valueOf( i ) );
            _lstGenderList.add( refItm );
            i++;
        }

        _lstContactModeList = new ReferenceList( );

        for ( String sItem : Constants.PROPERTY_KEY_CONTACT_MODE_LIST.split( SPLIT_PATTERN ) )
        {
            ReferenceItem refItm = new ReferenceItem( );
            refItm.setName( sItem );
            refItm.setCode( sItem );
            _lstContactModeList.add( refItm );
        }
    }

    /**
     * Get the identity of the current user
     *
     * @param request
     *            The request, with the user logged in
     * @return The XPage to display the identity of the user
     * @throws UserNotSignedException
     *             If the user is not logged in
     */
    @View( value = VIEW_GET_VIEW_IDENTITY, defaultView = true, securityTokenAction = ACTION_DO_MODIFY_IDENTITY )
    public XPage getViewIdentity( HttpServletRequest request ) throws UserNotSignedException
    {
        LuteceUser luteceUser = getConnectedUser( request );

        String strAppCode = request.getParameter( PARAMETER_APP_CODE );

        if ( _strAppCode == null || strAppCode != null && !strAppCode.equals( _strAppCode ) )
        {
            _bReInitAppCode = true;
            _strAppCode = strAppCode;
        }

        String strMyDashboardPropertiesPrefix = _dashboardPropertiesGroup.getDatastoreKeysPrefix( );

        IdentityDto identity = _dashboardIdentityUtils.getIdentity( luteceUser.getName( ) );
        _dashboardIdentity = _dashboardIdentityUtils.convertToDashboardIdentity( identity );

        _models.put( MARK_MYDASHBOARD_SITE_PROPERTIES, DatastoreService.getDataByPrefix( strMyDashboardPropertiesPrefix ).toMap( ) );
        _models.put( MARK_IDENTITY, _dashboardIdentity );
        _models.put( MARK_VIEW_MODE, Boolean.TRUE );
        _models.put( MARK_CONTACT_MODE_LIST, _lstContactModeList );
        _models.put( MARK_GENDER_LIST, _lstGenderList );
        _models.put( MARK_AVATAR_URL, getAvatarUrl( request ) );

        // check back url
        String strBackUrl = _authorizedUrlService.getServiceBackUrl( request );

        if ( !StringUtils.isEmpty( strBackUrl ) )
        {
            _models.put( MARK_SERVICE_URL, strBackUrl );
            String strServiceName = !StringUtils.isEmpty( _strAppCode ) ? _authorizedUrlService.getNameByApplicationCode( _strAppCode, strBackUrl ) : _authorizedUrlService.getName( strBackUrl );
            if ( !StringUtils.isEmpty( strServiceName ) )
            {
                _models.put( MARK_SERVICE_NAME, strServiceName );
            }
        }
        
        addMessage( request );
        
        return getXPage( TEMPLATE_GET_VIEW_MODIFY_IDENTITY, request.getLocale( ), _models );
    }

    /**
     * Get the XPage to modify the identity of the current user
     *
     * @param request
     *            The request
     * @return The XPage to display
     * @throws UserNotSignedException
     *             If the user has not signed in
     */
    @View( value = VIEW_GET_MODIFY_IDENTITY, securityTokenAction = ACTION_DO_MODIFY_IDENTITY )
    public XPage getModifyIdentity( HttpServletRequest request ) throws UserNotSignedException
    {
        LuteceUser luteceUser = getConnectedUser( request );
        
        String strAppCode = request.getParameter( PARAMETER_APP_CODE );

        if ( _strAppCode == null || strAppCode != null && !strAppCode.equals( _strAppCode ) )
        {
            _bReInitAppCode = true;
            _strAppCode = strAppCode;
        }

        if ( ( _dashboardIdentity == null ) || ( _dashboardIdentity.getConnectionId( ) == null ) || !_dashboardIdentity.getConnectionId( ).getValue( ).equals( luteceUser.getName( ) ) )
        {
            IdentityDto identity = _dashboardIdentityUtils.getIdentity( luteceUser.getName( ) );
            _dashboardIdentity = _dashboardIdentityUtils.convertToDashboardIdentity( identity );
        }

        String strMyDashboardPropertiesPrefix = _dashboardPropertiesGroup.getDatastoreKeysPrefix( );


        _models.put( MARK_MYDASHBOARD_SITE_PROPERTIES, DatastoreService.getDataByPrefix( strMyDashboardPropertiesPrefix ).toMap( ) );
        _models.put( MARK_IDENTITY, _dashboardIdentity );
        _models.put( MARK_VIEW_MODE, Boolean.FALSE );
        _models.put( MARK_CONTACT_MODE_LIST, _lstContactModeList );
        _models.put( MARK_GENDER_LIST, _lstGenderList );
        _models.put( MARK_AVATAR_URL, getAvatarUrl( request ) );
        _models.put( MARK_AVATARSERVER_POST_URL, AVATARSERVER_POST_URL );

        // get BackUrl
        String strBackUrl = _authorizedUrlService.getServiceBackUrl( request );
        if ( !StringUtils.isEmpty( strBackUrl ) )
        {
            _models.put( MARK_SERVICE_URL, strBackUrl );
            String strServiceName = !StringUtils.isEmpty( _strAppCode ) ? _authorizedUrlService.getNameByApplicationCode( _strAppCode, strBackUrl ) : _authorizedUrlService.getName( strBackUrl );
            if ( !StringUtils.isEmpty( strServiceName ) )
            {
                _models.put( MARK_SERVICE_NAME, strServiceName );
            }
        }
        
        addMessage( request );

        return getXPage( TEMPLATE_GET_VIEW_MODIFY_IDENTITY, request.getLocale( ), _models );
    }

    private void addMessage( HttpServletRequest request )
    {
        String strErrorMessageInSession = _dashboardIdentityUtils.getMessageInSession( true, true, request );
        String stInfoMessageInSession = _dashboardIdentityUtils.getMessageInSession( false, true, request );
        
        if( StringUtils.isNotEmpty( strErrorMessageInSession ) )
        {
            addError( strErrorMessageInSession, request.getLocale( ) );
        }
        if( StringUtils.isNotEmpty( stInfoMessageInSession ) )
        {
            addInfo( stInfoMessageInSession, request.getLocale( ) );
        }
    }

    /**
     * Get the XPage to modify the identity of the current user
     *
     * @param request
     *            The request
     * @return The XPage to display
     * @throws UserNotSignedException
     *             If the user has not signed in
     */
    @View( value = VIEW_GET_CHECK_IDENTITY, securityTokenAction = ACTION_DO_CHECK_IDENTITY )
    public XPage getCheckIdentity( HttpServletRequest request ) throws UserNotSignedException
    {
        LuteceUser luteceUser = getConnectedUser( request );
        String strAppCode = request.getParameter( PARAMETER_APP_CODE );

        if ( _strAppCode == null || strAppCode != null && !strAppCode.equals( _strAppCode ) )
        {
            _bReInitAppCode = true;
            _strAppCode = strAppCode;
        }
        

        try
        {
            _checkdIdentity = _dashboardIdentityService.getDashBoardIdentity( _strAppCode, luteceUser.getName( ) );
        } 
        catch ( AppException e )
        {
            AppLogService.error( "An error appear during retreaving Identity information for app_code {} and user guid {} ", strAppCode, luteceUser.getName( ), e );
            return getXPage( TEMPLATE_GET_VIEW_ERROR, request.getLocale( ) );
        }

        _bReInitAppCode = false;

        String strMyDashboardPropertiesPrefix = _dashboardPropertiesGroup.getDatastoreKeysPrefix( );

        
        _models.put( MARK_MYDASHBOARD_SITE_PROPERTIES, DatastoreService.getDataByPrefix( strMyDashboardPropertiesPrefix ).toMap( ) );
        _models.put( MARK_IDENTITY, _checkdIdentity );
        _models.put( MARK_CONTACT_MODE_LIST, _lstContactModeList );
        _models.put( MARK_GENDER_LIST, _lstGenderList );
        _models.put( MARK_AVATAR_URL, getAvatarUrl( request ) );
        _models.put( MARK_AVATARSERVER_POST_URL, AVATARSERVER_POST_URL );
        _models.put( MARK_MANDATORY_INFORMATIONS_SAVED, _bMandatoryInformationsSaved );
        _models.put( MARK_APP_CODE, _strAppCode );
        
        // check back url in session

        String strBackUrl = _authorizedUrlService.getServiceBackUrl( request );
        if ( !StringUtils.isEmpty( strBackUrl ) )
        {
            _models.put( MARK_SERVICE_URL, strBackUrl );
        }
        
        ServiceContractSearchResponse serviceContract = _dashboardIdentityService.getActiveServiceContract( _strAppCode );
        if( serviceContract != null && serviceContract.getServiceContract( ) != null ) {
            _dashboardIdentityUtils.setNumericServiceNameInSession( serviceContract.getServiceContract( ).getName( ), request );
            _models.put( MARK_SERVICE_NAME, serviceContract.getServiceContract( ).getName( ) );
        } else {
            AppLogService.error( "No Service contract was found for this application: ", _strAppCode );

            _models.put(MARK_ERROR_CODE, ERROR_SERVICE_CONTRACT_NOT_FOUND);
            return getXPage( TEMPLATE_GET_VIEW_ERROR, request.getLocale( ), _models );
        }        
        
        if ( _strAppCode != null && _checkdIdentity != null )
        {
            String strAppCodeMonParis = _strAppCodeMonParis;
            
            if ( _strAppCode.equals( strAppCodeMonParis )  && _dashboardIdentityUtils.getIdentityCoverage(luteceUser.getName( ), _strAppCode) == 1)
            {
            	//Add  roles for services contract mon paris if the user have a coverage =1
                String strRoleCertifier = _strRoleCsRequirementsFullFilled;
                
                if( luteceUser.getRoles( ) != null )
                {
                    if( !Arrays.stream( luteceUser.getRoles( ) ).anyMatch( x -> x.equals( strRoleCertifier ) ) )
                    {
                        luteceUser.addRoles( Arrays.asList( strRoleCertifier ) );
                    }
                }
                else
                {
                    luteceUser.setRoles( Arrays.asList( strRoleCertifier ) );
                }
            }
            
            _models.put( MARK_NEED_CERTIFICATION_FC, _dashboardIdentityService.needCertification( _strAppCode, luteceUser.getName( ), _checkdIdentity, Arrays.asList( PROPERTY_COMPLETION_ATTRIBUTES_NEED_FC.split( "," ) ), 400, 700 ) );
  
            boolean bLoginNeedCertification = _dashboardIdentityService.needCertification( _strAppCode, luteceUser.getName( ), _checkdIdentity, Arrays.asList( Constants.ATTRIBUTE_DB_IDENTITY_LOGIN ), PROPERTY_IDENTITYSTORE_EMAIL_LEVEL_MIN,700 )
                    && ( StringUtils.isEmpty( _checkdIdentity.getLogin( ).getCertifierCode( ) ) || !_checkdIdentity.getLogin( ).getCertifierCode( ).equals( PROPERTY_IDENTITYSTORE_EMAIL_CERTIFIER_CODE ) );

            if( bLoginNeedCertification && StringUtils.isNotEmpty( PROPERTY_REDIRECT_URL_CERTIFY_EMAIL ) )
            {
               return redirect( request, PROPERTY_REDIRECT_URL_CERTIFY_EMAIL + "&type=login" ) ;
            }
 
            boolean bContactEmailNeedCertification = _dashboardIdentityService.needCertification( _strAppCode, luteceUser.getName( ), _checkdIdentity, Arrays.asList( Constants.ATTRIBUTE_DB_IDENTITY_EMAIL ), PROPERTY_IDENTITYSTORE_EMAIL_LEVEL_MIN, 700 )
                    && ( StringUtils.isEmpty( _checkdIdentity.getEmail( ).getCertifierCode( ) ) || !_checkdIdentity.getEmail( ).getCertifierCode( ).equals( PROPERTY_IDENTITYSTORE_EMAIL_CERTIFIER_CODE ) );
            
            if( ( bContactEmailNeedCertification || StringUtils.isEmpty( _checkdIdentity.getEmail( ).getValue( ) ) ) && StringUtils.isNotEmpty( PROPERTY_REDIRECT_URL_CERTIFY_EMAIL ) )
            {
               return redirect( request, PROPERTY_REDIRECT_URL_CERTIFY_EMAIL + "&type=email" ) ;
            }
            
            _models.put( MARK_NEED_EMAIL_CERTIFICATION, bContactEmailNeedCertification );
            _models.put( MARK_NEED_LOGIN_CERTIFICATION, bLoginNeedCertification );
            _models.put( MARK_NEED_ATTACHMENT_CERTIFICATION, needAttachmentCertification( luteceUser, serviceContract ) );
        }

        // reinit Information
        _bMandatoryInformationsSaved = false;

        return getXPage( TEMPLATE_GET_VIEW_CHECK_IDENTITY, request.getLocale( ), _models );
    }

    private boolean needAttachmentCertification( LuteceUser luteceUser, ServiceContractSearchResponse serviceContract )
    {
        return serviceContract != null && serviceContract.getServiceContract( ) != null && serviceContract.getServiceContract( ).isAuthorizedAttachementCertification( ) &&
        _dashboardIdentityService.needCertification( _strAppCode, luteceUser.getName( ), _checkdIdentity, Arrays.asList( PROPERTY_COMPLETION_ATTRIBUTES_NEED_FC.split( "," ) ), PROPERTY_CERTIFICATION_PJ_LEVEL_MIN, PROPERTY_CERTIFICATION_PJ_LEVEL_MAX );
    }
    
    
    /**
     * Do the modification of the user identity
     *
     * @param request
     *            The request
     * @return The next view to redirect to
     * @throws UserNotSignedException
     *             If the user has not signed in
     * @throws AccessDeniedException 
     */
    @Action( ACTION_DO_MODIFY_IDENTITY )
    public XPage doModifyIdentity( HttpServletRequest request ) throws UserNotSignedException, AccessDeniedException
    {

        _authorizedUrlService.getServiceBackUrl( request );
        checkUserAuthentication( request );

        if ( _dashboardIdentity == null || request.getParameter( PARAMETER_BACK ) != null )
        {
            return redirectView( request, VIEW_GET_VIEW_IDENTITY );
        }

        // fill dashboardIdentity from submitted form
        _dashboardIdentityService.populateDashboardIdentity( _dashboardIdentity, request );
        _dashboardIdentity.getLastName().setMandatory( true );
        _dashboardIdentity.getFirstname().setMandatory( true );
         _dashboardIdentity.getBirthdate().setMandatory( true );
         _dashboardIdentity.getGender( ).setMandatory( true );
       
        
        Map<String, String> hashErros = _dashboardIdentityService.checkDashboardIdentityFields( _dashboardIdentity, request, false );
        if ( !hashErros.isEmpty( ) )
        {
            hashErros.forEach( ( x, y ) -> addError( y ) );
            return redirectView( request, VIEW_GET_MODIFY_IDENTITY );
        }
        
        //Suspicious identity
        if( _dashboardIdentityService.existSuspiciousIdentities( _dashboardIdentity,_dashboardIdentityUtils.getAllSuspiciousIdentityRules( ) ) )
        {
            _dashboardIdentityUtils.setCurrentDashboardIdentityInSession( request, _dashboardIdentity );
            _dashboardIdentityUtils.setRedirectUrlAfterCompletionInSession( PROPERTY_REDIRECT_MODIFY_ACCOUNT_PAGE, PROPERTY_REDIRECT_MODIFY_ACCOUNT_VIEW, request );
            
            return redirect( request, VIEW_SUSPICION_IDENTITY_COMPLETION, PARAMETER_ORIGIN_ACTION, Constants.ORIGIN_ACTION_MODIFY_ACCOUNT );
        }
        
        try
        {
            _dashboardIdentityService.updateDashboardIdentity( _dashboardIdentity, false );
        } catch ( Exception appEx )
        {

            AppLogService.error( "An error appear during updating Identity information for  user guid {} ", _dashboardIdentity.getConnectionId( ), appEx );

            addError( Constants.MESSAGE_ERROR_UPDATE_IDENTITY, request.getLocale( ) );

            return redirectView( request, VIEW_GET_MODIFY_IDENTITY );
        }

        // reint dashboard and check identity informations
        _dashboardIdentity = null;
        _checkdIdentity = null;

        addInfo( Constants.MESSAGE_INFO_IDENTITY_UPDATED, request.getLocale( ) );

        return redirectView( request, VIEW_GET_VIEW_IDENTITY );
    }

    
    /**
     * Do the modification of the user identity
     *
     * @param request
     *            The request
     * @return The next view to redirect to
     * @throws UserNotSignedException
     *             If the user has not signed in
     * @throws AccessDeniedException 
     */
    @Action( ACTION_DO_CHECK_IDENTITY )
    public XPage doCheckIdentity( HttpServletRequest request ) throws UserNotSignedException, AccessDeniedException
    {
        
        checkUserAuthentication( request );
        _authorizedUrlService.getServiceBackUrl( request );

        if ( _checkdIdentity == null || request.getParameter( PARAMETER_BACK ) != null )
        {
            return redirectView( request, VIEW_GET_CHECK_IDENTITY );
        }

        // fill dashboardIdentity from submitted form
        _dashboardIdentityService.populateDashboardIdentity( _checkdIdentity, request );
        Map<String, String> hashErros = _dashboardIdentityService.checkDashboardIdentityFields( _checkdIdentity, request, true );
        hashErros.putAll( _dashboardIdentityService.checkDashboardIdentityFieldsFromServiceContract( _checkdIdentity, request, true, _strAppCode ) );
        if ( !hashErros.isEmpty( ) )
        {
            hashErros.forEach( ( x, y ) -> addError( y, x ) );
            return redirectView( request, VIEW_GET_CHECK_IDENTITY );
        }
        
        //Suspicious identity
        if( !_dashboardIdentityUtils.isCertifiedIdentity( _checkdIdentity ) && _dashboardIdentityService.existSuspiciousIdentities( _checkdIdentity,_dashboardIdentityUtils.getAllSuspiciousIdentityRules( ) ) )
        {
            _dashboardIdentityUtils.setCurrentDashboardIdentityInSession( request, _checkdIdentity );
            _dashboardIdentityUtils.setRedirectUrlAfterCompletionInSession( PROPERTY_REDIRECT_MODIFY_ACCOUNT_PAGE, PROPERTY_REDIRECT_COMPLETION_ACCOUNT_VIEW, request );
            
            //Numeric service name
            ServiceContractSearchResponse serviceContract = _dashboardIdentityService.getActiveServiceContract( _strAppCode );
            if( serviceContract != null && serviceContract.getServiceContract( ) != null )
            {
                _dashboardIdentityUtils.setNumericServiceNameInSession( serviceContract.getServiceContract( ).getName( ), request );
            }
            
            return redirect( request, VIEW_SUSPICION_IDENTITY_COMPLETION, PARAMETER_ORIGIN_ACTION, Constants.ORIGIN_ACTION_COMPLETION_ACCOUNT );
        }
        
        try
        {
            _dashboardIdentityService.updateDashboardIdentity( _checkdIdentity, false );
        } catch ( Exception appEx )
        {
            addError( Constants.MESSAGE_ERROR_UPDATE_IDENTITY, request.getLocale( ) );

            return redirectView( request, VIEW_GET_CHECK_IDENTITY );
        }
        // reint dashboard and check identity informations
        _dashboardIdentity = null;
        _checkdIdentity = null;
        addInfo( Constants.MESSAGE_INFO_IDENTITY_UPDATED, request.getLocale( ) );
        _bMandatoryInformationsSaved = true;

        return redirectView( request, VIEW_GET_CHECK_IDENTITY );
    }

    /**
     * get connected user
     *
     * @param request
     *            request
     * @return lutece user
     * @throws UserNotSignedException
     *             if user is not connected
     */
    /**
     * The home page of the site, as an absolute url: the root forward url is relative to the webapp
     * (jsp/site/Portal.jsp), and a redirect from jsp/site/Portal.jsp would resolve it against jsp/site/.
     *
     * @param request
     *            the request
     * @return the url of the home page
     */
    private static String getHomeUrl( HttpServletRequest request )
    {
        String strRootForwardUrl = AppPathService.getRootForwardUrl( );
        if ( StringUtils.isNotEmpty( strRootForwardUrl ) && ( strRootForwardUrl.matches( "^[a-zA-Z][a-zA-Z0-9+.-]*://.*" ) || strRootForwardUrl.startsWith( "/" ) ) )
        {
            return strRootForwardUrl;
        }
        return AppPathService.getBaseUrl( request ) + StringUtils.defaultString( strRootForwardUrl );
    }

    private LuteceUser getConnectedUser( HttpServletRequest request ) throws UserNotSignedException
    {
        LuteceUser luteceUser = SecurityService.isAuthenticationEnable( ) ? SecurityService.getInstance( ).getRegisteredUser( request ) : null;

        if ( luteceUser == null )
        {
            throw new UserNotSignedException( );
        }

        return luteceUser;
    }

    /**
     * check if user is authenticated
     *
     * @param request
     *            request
     * @throws UserNotSignedException
     *             if user is not connected
     */
    private void checkUserAuthentication( HttpServletRequest request ) throws UserNotSignedException
    {
        getConnectedUser( request );
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_LAST_NAME )
    public XPage validateLastName( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent(
                getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_LAST_NAME, Constants.PROPERTY_KEY_VALIDATION_REGEXP_LAST_NAME, Constants.MESSAGE_ERROR_VALIDATION_LASTNAME ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_PREFERRED_USERNAME )
    public XPage validatePreferredUserName( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, "preferredUsername", Constants.PROPERTY_KEY_VALIDATION_REGEXP_PREFERREDUSERNAME, Constants.MESSAGE_ERROR_VALIDATION_PREFFEREDUSERNAME ) );

        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_FISRTNAME )
    public XPage validateFirstName( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, "firstname", Constants.PROPERTY_KEY_VALIDATION_REGEXP_FIRSTNAME, Constants.MESSAGE_ERROR_VALIDATION_FIRSTNAME ) );

        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_BIRTHDATE )
    public XPage validateBirthDate( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, "birthdate", Constants.PROPERTY_KEY_VALIDATION_REGEXP_BIRTHDATE, Constants.MESSAGE_ERROR_VALIDATION_BIRTHDATE ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_BIRTHPLACE )
    public XPage validateBirthPlace( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, "birthplace", Constants.PROPERTY_KEY_VALIDATION_REGEXP_BIRTHPLACE, Constants.MESSAGE_ERROR_VALIDATION_BIRTHPLACE ) );

        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_BIRTHCOUNTRY )
    public XPage validateBirthCountry( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent(
                getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_BIRTHCOUNTRY, Constants.PROPERTY_KEY_VALIDATION_REGEXP_BIRTHCOUNTRY, Constants.MESSAGE_ERROR_VALIDATION_BIRTHCOUNTRY ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_ADDRESS )
    public XPage validateAddress( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_ADDRESS, Constants.PROPERTY_KEY_VALIDATION_REGEXP_ADDRESS, Constants.MESSAGE_ERROR_VALIDATION_ADDRESS ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_ADDRESS_DETAIL )
    public XPage validateAddressDetail( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_ADDRESS_DETAIL, Constants.PROPERTY_KEY_VALIDATION_REGEXP_ADDRESS_DETAIL,
                Constants.MESSAGE_ERROR_VALIDATION_ADDRESS_DETAIL ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_ADDRESS_POSTALCODE )
    public XPage validateAddressPostalCode( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_ADDRESS_POSTAL_CODE, Constants.PROPERTY_KEY_VALIDATION_REGEXP_ADDRESS_POSTALCODE,
                Constants.MESSAGE_ERROR_VALIDATION_ADDRESS_POSTALCODE ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_ADDRESS_CITY )
    public XPage validateAddressCity( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent(
                getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_ADDRESS_CITY, Constants.PROPERTY_KEY_VALIDATION_REGEXP_ADDRESS_CITY, Constants.MESSAGE_ERROR_VALIDATION_ADDRESS_CITY ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_EMAIL )
    public XPage validateEmail( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_EMAIL, null, Constants.MESSAGE_ERROR_VALIDATION_EMAIL ) );

        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_PHONE )
    public XPage validatePhone( HttpServletRequest request )
    {
        XPage xpContent = getXPage( );
        xpContent.setContent( getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_PHONE, Constants.PROPERTY_KEY_VALIDATION_REGEXP_PHONE, Constants.MESSAGE_ERROR_VALIDATION_PHONE ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    /**
     * @param request
     *            the request
     * @return an XPage object with validation error message
     */
    @View( VIEW_VALIDATE_MOBILEPHONE )
    public XPage validateMobilePhone( HttpServletRequest request )
    {

        XPage xpContent = getXPage( );
        xpContent.setContent(
                getErrorValidation( request, Constants.ATTRIBUTE_DB_IDENTITY_MOBILE_PHONE, Constants.PROPERTY_KEY_VALIDATION_REGEXP_MOBILEPHONE, Constants.MESSAGE_ERROR_VALIDATION_MOBILEPHONE ) );
        xpContent.setStandalone( true );

        return xpContent;
    }

    private String getErrorValidation( HttpServletRequest request, String strAttributeKey, String strRegExp, String i18nErrorMessage )
    {

        return getErrorValidation( request, strAttributeKey, strRegExp, i18nErrorMessage, false );

    }

    /**
     * 
     * @param request
     *            the HttpServletRequest
     * @param strAttributeKey
     *            the attributeKey to test
     * @param strRegExp
     *            the regExp who verify the submit value
     * @param i18nErrorMessage
     *            the I18nError message to display
     * @return Empty if no error appear otherwise return the errorMessage
     */
    private String getErrorValidation( HttpServletRequest request, String strAttributeKey, String strRegExp, String i18nErrorMessage, boolean bCheckMandatory )
    {
        String strError = StringUtils.EMPTY;
        if ( strAttributeKey.equals( Constants.ATTRIBUTE_DB_IDENTITY_EMAIL ) && ( request.getParameter( strAttributeKey ) == null
                || ( StringUtils.isEmpty( strAttributeKey ) && !EmailValidator.getInstance( ).isValid( request.getParameter( strAttributeKey ) ) ) ) )
        {
            strError = I18nService.getLocalizedString( i18nErrorMessage, request.getLocale( ) );

        }

        else if ( request.getParameter( strAttributeKey ) == null || !request.getParameter( strAttributeKey ).matches( strRegExp ) )
        {
            strError = I18nService.getLocalizedString( i18nErrorMessage, request.getLocale( ) );
        } else if ( bCheckMandatory && StringUtils.isBlank( request.getParameter( strAttributeKey ) ) )
        {

            strError = I18nService.getLocalizedString( Constants.MESSAGE_ERROR_EMPTY_ERROR_PREFIX + strAttributeKey, request.getLocale( ) );

        }

        return strError;

    }

    /**
     * Return the avatar URL
     * 
     * @param request
     *            The HTTP request
     * @return The URL
     */
    private String getAvatarUrl( HttpServletRequest request )
    {
        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );

        return AvatarService.getAvatarUrl( user.getEmail( ) );
    }

    @View( value = VIEW_SUSPICION_IDENTITY_COMPLETION, securityTokenAction = ACTION_DO_COMPLETE_SUSPICIOUS_IDENTITY )
    public XPage getViewSuspiciousIdentity( HttpServletRequest request )
    {
        _originActionCompletion = request.getParameter( PARAMETER_ORIGIN_ACTION );

        DashboardIdentity dasboardIdentitySession = _dashboardIdentityUtils.getCurrentDashboardIdentityInSession( request );

        if ( dasboardIdentitySession == null )
        {
            return redirect( request, getHomeUrl( request ) );
        }
        
        //Do not show the completion screen if all attributes are filled
        if( !DashboardIdentityUtils.isContaintEmptyAttribute ( dasboardIdentitySession, Arrays.asList( PROPERTY_LIST_ATTRIBUTES_TO_CHECK.split( ";" ) ) ) )
        {
            // redirection vers la page ayant demander la completion
            return redirect( request, _dashboardIdentityUtils.getRedirectUrlAfterCompletionInSession( request ) );
        }
        
        _models.put( MARK_GENDER_LIST, _lstGenderList );
        _models.put( MARK_IDENTITY, _completionIdentity == null ? dasboardIdentitySession : _completionIdentity );
        _models.put( MARK_ORIGIN_ACTION, _originActionCompletion );
        _models.put( MARK_NS_NAME, _dashboardIdentityUtils.getNumericServiceNameInSession( request ) );
        
        return getXPage( TEMPLATE_SUSPICIOUS_COMPLETE_IDENTITY, I18nService.getDefaultLocale( ), _models );
    }

    @Action( ACTION_DO_COMPLETE_SUSPICIOUS_IDENTITY )
    public XPage doCompleteSuspiciousIdentity( HttpServletRequest request ) throws AccessDeniedException
    {
        
        DashboardIdentity dasboardIdentitySession = _dashboardIdentityUtils.getCurrentDashboardIdentityInSession( request );

        if ( dasboardIdentitySession == null )
        {
            return redirect( request, getHomeUrl( request ) );
        }

        // Account creation with a suspicious identity: a birth in France must reference a city selected in the geocodes
        // referential, the duplicate rules compare the birthplace code. Checked on the request before populating the
        // identity in session, so that the completion view displays the error
        if ( String.valueOf( Constants.ORIGIN_ACTION_CREATE_ACCOUNT ).equals( _originActionCompletion )
                && Constants.BIRTHCOUNTRY_CODE_FRANCE.equals( StringUtils.trim( request.getParameter( Constants.ATTRIBUTE_DB_IDENTITY_BIRTHCOUNTRY_CODE ) ) )
                && StringUtils.isBlank( request.getParameter( Constants.ATTRIBUTE_DB_IDENTITY_BIRTHPLACE_CODE ) ) )
        {
            addError( Constants.MESSAGE_ERROR_COMPLETE_IDENTITY_BIRTHPLACE_CODE, request.getLocale( ) );
            return redirect( request, VIEW_SUSPICION_IDENTITY_COMPLETION, PARAMETER_ORIGIN_ACTION, Constants.ORIGIN_ACTION_CREATE_ACCOUNT );
        }

        _completionIdentity = _dashboardIdentityUtils.initMandatoryAttributeForCompletionIdentity( dasboardIdentitySession, _originActionCompletion );

        _dashboardIdentityService.populateDashboardIdentity( _completionIdentity, request );

        Map<String, String> hashErros = _dashboardIdentityService.checkDashboardIdentityFields( _completionIdentity, request, false );
        if ( !hashErros.isEmpty( ) )
        {
            hashErros.forEach( ( x, y ) -> addError( y ) );
            return redirect( request, VIEW_SUSPICION_IDENTITY_COMPLETION, PARAMETER_ORIGIN_ACTION, Integer.parseInt( _originActionCompletion ));
        }

        _dashboardIdentityUtils.updateDashboardIdentityInSession( _completionIdentity, dasboardIdentitySession );

        _dashboardIdentityUtils.setCurrentDashboardIdentityInSession( request, dasboardIdentitySession );

        // redirection vers la page ayant demander la completion
        String strRedirectUrl = _dashboardIdentityUtils.getRedirectUrlAfterCompletionInSession( request );

        return redirect( request, strRedirectUrl );

    }

}
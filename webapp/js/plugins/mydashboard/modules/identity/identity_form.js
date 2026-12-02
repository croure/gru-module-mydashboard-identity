/**
 * Identity forms of module-mydashboard-identity (modify and check identity), without jQuery.
 *
 * - birth date: jj/mm/aaaa mask;
 * - birth country and place: the country can be entered once the birth date is valid; the place is an autocomplete
 *   for a birth in France, a free text for a birth abroad, an empty value while the date or the country is missing;
 * - address: BAN autocomplete (module-address-autocomplete, SuggestPOI) filling the postal code and the city, and an
 *   address typed with its postal code and city split into the three fields.
 *
 * Every element is optional: a field the page does not show is left alone.
 */
( function( ) {
	'use strict';

	var MYDASHBOARD_IDENTITY = window.MYDASHBOARD_IDENTITY || ( window.MYDASHBOARD_IDENTITY = { } );

	function byId( id ) {
		return document.getElementById( id );
	}

	function isValidDate( value ) {
		var match = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec( value || '' );
		if ( !match ) {
			return false;
		}
		var date = new Date( +match[3], +match[2] - 1, +match[1] );
		return date.getFullYear( ) === +match[3] && date.getMonth( ) === +match[2] - 1 && date.getDate( ) === +match[1];
	}

	function maskDate( input ) {
		input.addEventListener( 'input', function( ) {
			var digits = input.value.replace( /\D/g, '' ).substring( 0, 8 );
			var value = digits.substring( 0, 2 );
			if ( digits.length > 2 ) {
				value += '/' + digits.substring( 2, 4 );
			}
			if ( digits.length > 4 ) {
				value += '/' + digits.substring( 4 );
			}
			input.value = value;
		} );
	}

	MYDASHBOARD_IDENTITY.maskDate = maskDate;

	/**
	 * Birth date, country and place.
	 *
	 * @param {string} strCountryValue the birth country when the page does not let the user change it
	 */
	MYDASHBOARD_IDENTITY.initBirthFields = function( strCountryValue ) {
		var birthdate = byId( 'birthdate' );
		var countryInput = byId( 'birthcountry-input' );
		var countryCode = byId( 'birthcountry_code' );
		var helpCountry = byId( 'helpBirthCountry' );
		var placeAutocomplete = byId( 'autocompleteBirthPlaceDiv' );
		var placeAutocompleteInput = byId( 'birthplace-input' );
		var placeFree = byId( 'birthPlaceDiv' );
		var placeFreeInput = byId( 'birthplace-free' );
		var placeEmpty = byId( 'birthplace-empty' );
		var placeCode = byId( 'birthplace_code' );
		var helpPlace = byId( 'helpBirthPlace' );

		if ( !birthdate ) {
			return;
		}
		if ( birthdate.type !== 'hidden' ) {
			maskDate( birthdate );
		}

		function country( ) {
			return countryInput ? countryInput.value.trim( ) : ( strCountryValue || '' );
		}

		function placeMode( ) {
			if ( !isValidDate( birthdate.value ) || country( ) === '' ) {
				return 'none';
			}
			return country( ).toUpperCase( ) === 'FRANCE' ? 'france' : 'free';
		}

		function showPlace( mode ) {
			if ( !placeAutocomplete || !placeFree ) {
				return; // the birth place is not editable on this page
			}
			placeAutocomplete.classList.toggle( 'd-none', mode === 'free' );
			placeFree.classList.toggle( 'd-none', mode !== 'free' );
			placeAutocompleteInput.disabled = mode !== 'france';
			placeFreeInput.disabled = mode !== 'free';
			placeEmpty.disabled = mode !== 'none';
			if ( helpPlace ) {
				helpPlace.classList.toggle( 'd-none', mode !== 'none' );
			}
			if ( mode === 'none' && placeCode ) {
				placeCode.value = '';
			}
		}

		function clearPlace( ) {
			if ( placeAutocompleteInput ) {
				placeAutocompleteInput.value = '';
			}
			if ( placeFreeInput ) {
				placeFreeInput.value = '';
			}
			if ( placeCode ) {
				placeCode.value = '';
			}
		}

		function refreshCountry( ) {
			if ( !countryInput ) {
				return; // the birth country is not editable on this page
			}
			var validDate = isValidDate( birthdate.value );
			countryInput.disabled = !validDate;
			if ( helpCountry ) {
				helpCountry.classList.toggle( 'd-none', validDate );
			}
			if ( !validDate ) {
				countryInput.value = '';
				if ( countryCode ) {
					countryCode.value = '';
				}
			}
		}

		refreshCountry( );
		showPlace( placeMode( ) );

		birthdate.addEventListener( 'keyup', function( ) {
			refreshCountry( );
			if ( !isValidDate( birthdate.value ) ) {
				clearPlace( );
			}
			showPlace( placeMode( ) );
		} );

		if ( countryInput && countryCode ) {
			var lastCountryCode = countryCode.value;
			// The autocomplete copies the selected country into these fields and fires change
			var onCountryChange = function( ) {
				if ( countryCode.value !== lastCountryCode || countryInput.value === '' ) {
					lastCountryCode = countryCode.value;
					clearPlace( );
					showPlace( placeMode( ) );
				}
			};
			countryCode.addEventListener( 'change', onCountryChange );
			countryInput.addEventListener( 'change', onCountryChange );
		}
	};

	/**
	 * Address with its postal code and city.
	 */
	MYDASHBOARD_IDENTITY.initAddress = function( ) {
		var addressContainer = byId( 'address' );
		var addressInput = byId( 'address-input' ) || addressContainer;
		var postalCode = byId( 'address_postalcode' );
		var city = byId( 'address_city' );

		if ( !addressInput || addressInput.type === 'hidden' ) {
			return;
		}
		if ( addressContainer && addressContainer !== addressInput && typeof window.SuggestPOI !== 'undefined' ) {
			new window.SuggestPOI( addressContainer );
			addressContainer.addEventListener( window.SuggestPOI.EVT_SELECT, function( event ) {
				var poi = event.detail.poi;
				if ( !poi || !poi.sourcePOI || !poi.sourcePOI.properties ) {
					return;
				}
				// Properties of the BAN API
				var properties = poi.sourcePOI.properties;
				addressInput.value = properties.name || '';
				if ( postalCode ) {
					postalCode.value = properties.postcode || '';
				}
				if ( city ) {
					city.value = properties.city || '';
				}
			} );
		}
		addressInput.addEventListener( 'keyup', function( ) {
			[ postalCode, city ].forEach( function( input ) {
				if ( input ) {
					input.classList.remove( 'is-invalid' );
				}
			} );
		} );
		// An address typed with its postal code and city: move them to their fields
		addressInput.addEventListener( 'blur', function( ) {
			var value = addressInput.value.trim( );
			var match = value.match( /(\d{5})\s*(.*)/ );
			if ( match ) {
				if ( postalCode ) {
					postalCode.value = match[1];
				}
				if ( city ) {
					city.value = match[2];
				}
				value = value.replace( match[0], '' ).trim( );
			}
			addressInput.value = value.replace( /,$/, '' );
		} );
	};
} )( );

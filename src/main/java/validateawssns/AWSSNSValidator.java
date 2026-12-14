package validateawssns;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.http.SdkHttpClient;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.messagemanager.sns.SnsMessageManager;
import software.amazon.awssdk.messagemanager.sns.model.SnsMessage;
import software.amazon.awssdk.regions.Region;

public class AWSSNSValidator {

    // Created once and reused: no per-request client, and the manager can cache the signing certificate
    private static final SdkHttpClient HTTP_CLIENT = UrlConnectionHttpClient.create();
    private static final Map<String, SnsMessageManager> MANAGERS = new ConcurrentHashMap<>();

    private static SnsMessageManager managerFor(String region) {
        return MANAGERS.computeIfAbsent(region, r -> SnsMessageManager.builder()
                .region(Region.of(r))
                .httpClient(HTTP_CLIENT)
                .build());
    }

    /** Returns "SUCCESS" only if the signature is valid AND the TopicArn equals expectedTopicARN. */
    public static String validateAWSSNS(String payload, String expectedTopicARN) {
        if (payload == null || payload.isBlank()) {
            return "InvalidMessage: empty payload";
        }
        if (expectedTopicARN == null) {
            return "InvalidConfig: expected topic ARN is missing";
        }

        String expected = expectedTopicARN.trim();
        // SNS topic ARN: arn:aws:sns:us-east-1:832667740662:ProjectUpdates
        String[] parts = expected.split(":");
        if (parts.length != 6 || !"arn".equals(parts[0]) || !"sns".equals(parts[2]) || parts[3].isEmpty()) {
            return "InvalidConfig: expected topic ARN is not a valid SNS topic ARN";
        }

        try {
            // Region comes from the configured ARN, never from the request
            SnsMessage message = managerFor(parts[3]).parseMessage(payload);   // throws if signature invalid

            if (!expected.equals(message.topicArn())) {
                System.out.println("ARN check  : MISMATCH (reject) received=" + message.topicArn() + " expected=" + expected);
                return "InvalidARN: received " + message.topicArn();
            }
            
            System.out.println("Signature  : VALID");
            System.out.println("Type       : " + message.type());
            System.out.println("MessageId  : " + message.messageId());
            System.out.println("TopicArn   : " + message.topicArn());
            System.out.println("Timestamp  : " + message.timestamp());
            System.out.println("SigVersion : " + message.signatureVersion());
            System.out.println("CertURL    : " + message.signingCertUrl());
            System.out.println("Message    : " + message.message());
            System.out.println("Signature  : " + message.signature());

            //System.out.println("SNS message valid: type=" + message.type() + " messageId=" + message.messageId());
           
            return "SUCCESS";
        } catch (SdkClientException e) {
            System.out.println("MessageValidationStatus  : INVALID - " + e.getMessage());
            return "InvalidMessage:" + e.getMessage();
        } catch (RuntimeException e) {
            System.out.println("MessageValidationStatus  : INVALID - " + e.getClass().getSimpleName());
            return "InvalidMessage:" + e.getClass().getSimpleName();
        }
    }
public static void main(String[] args) throws Exception {
		
		//String payload="";
		String payload =  "{\n  \"Type\" : \"Notification\",\n  \"MessageId\" : \"afb532dc-fa4c-5b38-9253-514b85a3c56f\",\n  \"TopicArn\" : \"arn:aws:sns:us-east-1:832667740662:ProjectUpdates\",\n  \"Subject\" : \"mcp\",\n  \"Message\" : \"testmessageformulepolices\",\n  \"Timestamp\" : \"2026-12-12T17:00:31.144Z\",\n  \"SignatureVersion\" : \"1\",\n  \"Signature\" : \"OC3jC73UooEMlSvDfdZXQbPmG/uTKUsgyW+mWskl5J4VkM3yiGVfwjEtIrAyKkPRWCa8Q+yomxmwkD/8ZR++kPcdaHkJllVjZ89KtLTFUnbOUfGGzq4zsig99UD1LT0rJrifP9TBqMF4ODusaAfvcHIrX2T1tGqE5TI3D+BMfs++9IfYRcwzzUGQtpPkakWJuG9mDk64rdGldLDlQ0qnMF8YvwGEVT77luN276rSDHaEVGsClzDf0FYNgqKymiY3Mqj19QFfYj14SWbWMabPS+esmBHUsTLzFBKNZy+LX/FzwFS+LxOLxwrqskJoyPb15Es3rLlzNT7o2pjsvqc81Q==\",\n  \"SigningCertURL\" : \"https://sns.us-east-1.amazonaws.com/SimpleNotificationService-1e59c4574facfe41babdb2d652f8ebef.pem\",\n  \"UnsubscribeURL\" : \"https://sns.us-east-1.amazonaws.com/?Action=Unsubscribe&SubscriptionArn=arn:aws:sns:us-east-1:832667740662:ProjectUpdates:e07a778c-eab6-40a4-bbd9-bf8efe85daad\"\n}";
    	//String payload =  "{\n  \"Type\" : \"Notification\",\n  \"MessageId\" : \"afb532dc-fa4c-5b38-9253-514b85a3c56f\",\n  \"TopicArn\" : \"arn:aws:sns:us-east-1:832667740662:ProjectUpdates\",\n  \"Subject\" : \"mcp\",\n  \"Message\" : \"testmessageformulepolices\",\n  \"Timestamp\" : \"2026-12-12T17:00:31.144Z\",\n  \"SignatureVersion\" : \"1\",\n  \"Signature\" : \"OC3jC73UooEMlSvDfdZXQbPmG/uTKUsgyW+mWskl5J4VkM3yiGVfwjEtIrAyKkPRWCa8Q+yomxmwkD/8ZR++kPcdaHkJllVjZ89KtLTFUnbOUfGGzq4zsig99UD1LT0rJrifP9TBqMF4ODusaAfvcHIrX2T1tGqE5TI3D+BMfs++9IfYRcwzzUGQtpPkakWJuG9mDk64rdGldLDlQ0qnMF8YvwGEVT77luN276rSDHaEVGsClzDf0FYNgqKymiY3Mqj19QFfYj14SWbWMabPS+esmBHUsTLzFBKNZy+LX/FzwFS+LxOLxwrqskJoyPb15Es3rLlzNT7o2pjsvqc81Q==\",\n  \"SigningCertURL\" : \"https://sns.us-east-1.amazonaws.com/SimpleNotificationService-1e59c4574facfe41babdb2d652f8ebef.pem\",\n  \"UnsubscribeURL\" : \"https://sns.us-east-1.amazonaws.com/?Action=Unsubscribe&SubscriptionArn=arn:aws:sns:us-east-1:832667740662:ProjectUpdates:e07a778c-eab6-40a4-bbd9-bf8efe85daad\"\n}";
    	String expectedTopicARN="arn:aws:sns:us-east-1:832667740662:ProjectUpdates";
		String status=AWSSNSValidator.validateAWSSNS(payload, expectedTopicARN);
		
		System.out.print("AWSSNS Status:" + status);
	}
}
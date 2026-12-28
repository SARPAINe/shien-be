# S3 CORS Configuration Guide

## Problem
When uploading directly to S3 from a browser using presigned URLs, you get a "NetworkError when attempting to fetch resource" error. This is because your S3 bucket doesn't have CORS (Cross-Origin Resource Sharing) configured.

## Solution

You need to add a CORS configuration to your S3 bucket to allow browser uploads.

### AWS Console Method

1. **Go to AWS S3 Console**
   - Navigate to https://console.aws.amazon.com/s3/
   - Find your bucket (the one specified in `S3_BUCKET_NAME`)

2. **Open CORS Configuration**
   - Click on your bucket name
   - Go to the "Permissions" tab
   - Scroll down to "Cross-origin resource sharing (CORS)"
   - Click "Edit"

3. **Add CORS Rules**
   Paste the following JSON configuration:

```json
[
    {
        "AllowedHeaders": [
            "*"
        ],
        "AllowedMethods": [
            "GET",
            "PUT",
            "POST",
            "DELETE",
            "HEAD"
        ],
        "AllowedOrigins": [
            "*"
        ],
        "ExposeHeaders": [
            "ETag",
            "x-amz-request-id",
            "x-amz-id-2"
        ],
        "MaxAgeSeconds": 3000
    }
]
```

4. **Save Changes**
   - Click "Save changes"

### AWS CLI Method

If you prefer using AWS CLI, run this command:

```bash
# First, create a file named cors-config.json with the above JSON content

# Then apply it to your bucket
aws s3api put-bucket-cors \
  --bucket YOUR_BUCKET_NAME \
  --cors-configuration file://cors-config.json
```

### For Production

For production environments, you should restrict the `AllowedOrigins` to your actual frontend domains:

```json
[
    {
        "AllowedHeaders": [
            "*"
        ],
        "AllowedMethods": [
            "GET",
            "PUT",
            "POST"
        ],
        "AllowedOrigins": [
            "https://yourdomain.com",
            "https://www.yourdomain.com",
            "http://localhost:3000"
        ],
        "ExposeHeaders": [
            "ETag"
        ],
        "MaxAgeSeconds": 3000
    }
]
```

## Verification

After configuring CORS:

1. Wait a few seconds for the changes to propagate
2. Try uploading again using the test HTML file
3. The upload should now work successfully

## Additional Notes

- The `AllowedOrigins: ["*"]` setting allows requests from any domain (good for development)
- For production, always restrict to specific domains
- The `PUT` method is required for presigned upload URLs
- The `GET` method is required for presigned download URLs
- `MaxAgeSeconds` controls how long browsers cache the CORS preflight response

## Testing

After configuring CORS, open the `test-s3-upload.html` file and try uploading an image again. The upload should complete successfully and show you the image key.


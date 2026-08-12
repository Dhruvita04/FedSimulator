const API = "http://localhost:2030";
(function () {

    const originalFetch = window.fetch;

    window.fetch = async function (...args) {

        const [url, options = {}] = args;

        let requestBody = options.body;

        // Try to convert JSON request body into an object
        try {
            if (typeof requestBody === "string") {
                requestBody = JSON.parse(requestBody);
            }
        } catch (e) {
            // Not JSON, keep original value
        }

        console.group(
            `%cHTTP REQUEST`,
            "font-weight:bold;font-size:14px"
        );

        console.log(
            "%cURL:",
            "font-weight:bold",
            url
        );

        console.log(
            "%cMETHOD:",
            "font-weight:bold",
            options.method || "GET"
        );

        console.log(
            "%cHEADERS:",
            "font-weight:bold"
        );

        console.log(
            options.headers || {}
        );

        console.log(
            "%cREQUEST OBJECT:",
            "color:#4caf50;font-weight:bold"
        );

        console.log(requestBody);

        console.groupEnd();


        // Actually execute the original request
        const response = await originalFetch.apply(
            this,
            args
        );


        // Clone response so reading it doesn't
        // consume the response used by your application
        const clonedResponse =
            response.clone();


        let responseBody;

        try {
            responseBody =
                await clonedResponse.json();
        } catch (e) {

            try {
                responseBody =
                    await clonedResponse.text();
            } catch (e2) {
                responseBody =
                    "[Unable to read response]";
            }
        }


        console.group(
            `%cHTTP RESPONSE`,
            "font-weight:bold;font-size:14px"
        );

        console.log(
            "%cURL:",
            "font-weight:bold",
            url
        );

        console.log(
            "%cSTATUS:",
            "font-weight:bold",
            response.status
        );

        console.log(
            "%cRESPONSE OBJECT:",
            "font-weight:bold"
        );

        console.log(responseBody);

        console.groupEnd();


        return response;
    };

})();
const PRODUCT = {
    name: "Premium Wireless Headphones",
    price: 2499,
    PID: "SHOPNOW001",
    ITC: "HEADPHONES"
};

let quantity = 1;

function changeQuantity(value) {

    quantity += value;

    if (quantity < 1) {
        quantity = 1;
    }

    if (quantity > 10) {
        quantity = 10;
    }

    const element = document.getElementById("quantity");

    if (element) {
        element.innerText = quantity;
    }
}


function buyNow() {

    sessionStorage.setItem(
        "quantity",
        quantity
    );

    sessionStorage.setItem(
        "product",
        JSON.stringify(PRODUCT)
    );

    window.location.href = "/checkout.html";
}


function loadCheckout() {

    const storedQuantity =
        sessionStorage.getItem("quantity");

    if (storedQuantity) {
        quantity = Number(storedQuantity);
    }

    const amount =
        PRODUCT.price * quantity;

    const orderQuantity =
        document.getElementById("orderQuantity");

    const itemAmount =
        document.getElementById("itemAmount");

    const totalAmount =
        document.getElementById("totalAmount");

    if (orderQuantity) {
        orderQuantity.innerText = quantity;
    }

    if (itemAmount) {
        itemAmount.innerText =
            "₹" + amount.toLocaleString("en-IN");
    }

    if (totalAmount) {
        totalAmount.innerText =
            "₹" + amount.toLocaleString("en-IN");
    }
}


async function proceedPayment() {

    const loading =
        document.getElementById("loading");

    const error =
        document.getElementById("error");

    loading.classList.remove("hidden");
    error.classList.add("hidden");

    const amount =
        PRODUCT.price * quantity;

    /*
     * Unique PRN for this checkout.
     */
    const prn =
        "PRN" +
        Date.now();

    const request = {

        PID: PRODUCT.PID,

        PRN: prn,

        ITC: PRODUCT.ITC,

        AMT: amount.toFixed(2),

        ACC_NO: "",

        BankId: "049",

        RU: window.location.origin +
            "/success.html"

    };

    try {

        const response = await fetch(
            API + "/api/payment/build-request",
            {
                method: "POST",

                headers: {
                    "Content-Type":
                        "application/json"
                },

                body: JSON.stringify(request)
            }
        );

        if (!response.ok) {

            const text =
                await response.text();

            throw new Error(text);
        }

        const data =
            await response.json();

        /*
         * Save transaction details for
         * the simulated bank page.
         */
        sessionStorage.setItem(
            "paymentRequest",
            JSON.stringify(data)
        );

        sessionStorage.setItem(
            "PRN",
            prn
        );

        sessionStorage.setItem(
            "amount",
            amount.toFixed(2)
        );

        /*
         * For the simulator we don't redirect
         * to the real FedNet UAT URL.
         *
         * We use our local bank UI.
         */
        window.location.href =
            "/fednet.html";

    } catch (e) {

        loading.classList.add("hidden");

        error.innerText =
            "Unable to create payment: " +
            e.message;

        error.classList.remove("hidden");
    }
}


function loadFedNet() {

    const amount =
        sessionStorage.getItem("amount");

    const prn =
        sessionStorage.getItem("PRN");

    const bankAmount =
        document.getElementById("bankAmount");

    const bankPrn =
        document.getElementById("bankPrn");

    if (bankAmount) {
        bankAmount.innerText =
            "₹" +
            Number(amount || 0)
                .toLocaleString("en-IN");
    }

    if (bankPrn) {
        bankPrn.innerText =
            prn || "-";
    }
}


async function bankLogin() {

    const customerId =
        document.getElementById("customerId").value;

    const password =
        document.getElementById("password").value;

    const error =
        document.getElementById("bankError");

    if (!customerId || !password) {

        error.innerText =
            "Enter customer ID and password.";

        error.classList.remove("hidden");

        return;
    }

    if (
        customerId !== "demo" ||
        password !== "demo"
    ) {

        error.innerText =
            "Invalid simulator credentials. Use demo / demo.";

        error.classList.remove("hidden");

        return;
    }

    const paymentRequest =
        JSON.parse(
            sessionStorage.getItem(
                "paymentRequest"
            )
        );

    try {

        /*
         * Simulate the bank processing the
         * encrypted request.
         */
        const response = await fetch(
            API + "/api/mock-bank/pay",
            {
                method: "POST",

                headers: {
                    "Content-Type":
                        "application/json"
                },

                body: JSON.stringify({
                    enc: paymentRequest.enc,
                    iv: paymentRequest.iv
                })
            }
        );

        if (!response.ok) {
            throw new Error(
                await response.text()
            );
        }

        const bankResponse =
            await response.json();

        /*
         * Send bank response back to the
         * simulator's payment-response
         * endpoint.
         */
        const processResponse =
            await fetch(
                API +
                "/api/payment/process-response",
                {
                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/json"
                    },

                    body: JSON.stringify({
                        encresp:
                            bankResponse.encresp,

                        iv:
                            bankResponse.iv
                    })
                }
            );

        if (!processResponse.ok) {

            throw new Error(
                await processResponse.text()
            );
        }

        const result =
            await processResponse.json();

        sessionStorage.setItem(
            "paymentResult",
            JSON.stringify(result)
        );

        window.location.href =
            "/success.html";

    } catch (e) {

        error.innerText =
            "Payment failed: " +
            e.message;

        error.classList.remove("hidden");
    }
}


function loadSuccess() {

    const result =
        JSON.parse(
            sessionStorage.getItem(
                "paymentResult"
            ) || "{}"
        );

    const params =
        result.params || {};

    document.getElementById(
        "successAmount"
    ).innerText =
        "₹" +
        Number(
            params.AMT || 0
        ).toLocaleString("en-IN");

    document.getElementById(
        "successPrn"
    ).innerText =
        params.PRN || "-";

    document.getElementById(
        "successBid"
    ).innerText =
        params.BID || "-";

    document.getElementById(
        "successStatus"
    ).innerText =
        result.paymentSuccess
            ? "SUCCESS"
            : "FAILED";
}


/*
 * Automatically initialize page.
 */
document.addEventListener(
    "DOMContentLoaded",
    () => {

        if (
            document.getElementById("orderQuantity")
        ) {
            loadCheckout();
        }

        if (
            document.getElementById("bankAmount")
        ) {
            loadFedNet();
        }

        if (
            document.getElementById("successAmount")
        ) {
            loadSuccess();
        }
    }
);
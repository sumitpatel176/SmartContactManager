console.log("hii");

const toggleSidebar = () =>{
if($(".sidebar").is(":visible")){

    //band krna

    $(".sidebar").css("display" , "none");
    $(".content").css("margin-left","0%");
}else{
    //show krna
    $(".sidebar").css("display" , "block");
    $(".content").css("margin-left","20%");
}
};
function deleteContact(id){
	
	swal({
	  title: "Are you sure?",
	  text: "do you want to delete this contact...",
	  icon: "warning",
	  buttons: true,
	  dangerMode: true,
	})
	.then((willDelete) => {
	  if (willDelete) {
	    
		window.location= "/user/delete/" +id;
	  } else {
	    swal("Your contact is safe!");
	  }
	});
}

function deleteUser(id){
	
	swal({
	  title: "Are you sure?",
	  text: "do you want to delete your account...",
	  icon: "warning",
	  buttons: true,
	  dangerMode: true,
	})
	.then((willDelete) => {
	  if (willDelete) {
	    
		window.location= "/user/deleteuser/" +id;
	  } else {
	    swal("Your account is safe!");
	  }
	});
}